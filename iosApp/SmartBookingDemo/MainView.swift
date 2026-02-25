import SwiftUI
import SmartBookingSDK
import FirebaseAuth
import FirebaseCore
import FirebaseFirestore

struct MainView: View {
    let user: AppUser
    let onSignOut: () -> Void
    
    @State private var inputText = "Book a haircut for tomorrow at 4 PM"
    @State private var resultText = ""
    @State private var bookingMessage: String?
    @State private var isLoading = false
    
    private let sdk = SmartBookingSDK.companion.createDefault()
    private let firestore = Firestore.firestore()
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Signed in as \(user.email ?? user.uid)")
                    .font(.caption)
                
                Button("Sign Out", action: onSignOut)
                    .buttonStyle(.bordered)
                
                Divider()
                
                TextField("e.g. Book a haircut for tomorrow at 4 PM", text: $inputText)
                    .textFieldStyle(.roundedBorder)
                
                HStack(spacing: 12) {
                    Button("Parse with SDK") { parse() }
                        .buttonStyle(.borderedProminent)
                    
                    Button("Book appointment") { book() }
                        .buttonStyle(.borderedProminent)
                        .disabled(isLoading)
                }
                
                if isLoading {
                    ProgressView()
                }
                
                if let msg = bookingMessage {
                    Text(msg)
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
                
                Text("Parsed result:")
                    .font(.headline)
                Text(resultText.isEmpty ? "—" : resultText)
                    .font(.system(.body, design: .monospaced))
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(24)
        }
    }
    
    private func parse() {
        let parsed = sdk.parse(input: inputText)
        resultText = """
        Service: \(parsed.serviceType.name)
        Date/Time: \(parsed.dateTime?.description ?? "—")
        Instant: \(parsed.instant?.description ?? "—")
        Confidence: \(parsed.confidence)
        Timezone: \(parsed.timezone ?? "—")
        """
        bookingMessage = nil
    }
    
    private func book() {
        let parsed = sdk.parse(input: inputText)
        guard let instant = parsed.instant else {
            bookingMessage = "No date/time in the phrase. Try e.g. 'tomorrow at 4 PM'."
            return
        }
        bookingMessage = nil
        guard FirebaseApp.app() != nil else {
            bookingMessage = "Add GoogleService-Info.plist and enable Firestore to save bookings."
            return
        }
        isLoading = true
        let startEpochMs = instant.epochSeconds * 1000
        let durationMs: Int64 = 60 * 60 * 1000 // 1 hour
        let endEpochMs = startEpochMs + durationMs
        let appointmentId = UUID().uuidString
        let timezone = parsed.timezone ?? "UTC"
        let data: [String: Any] = [
            "id": appointmentId,
            "serviceType": parsed.serviceType.name,
            "startEpochMs": startEpochMs,
            "endEpochMs": endEpochMs,
            "title": "\(parsed.serviceType.name) appointment",
            "userId": user.uid,
            "timezone": timezone,
            "reminderMinutesBefore": 60,
            "metadata": [String: String]()
        ]
        firestore.collection("appointments").document(appointmentId).setData(data) { [self] error in
            DispatchQueue.main.async {
                isLoading = false
                if let e = error {
                    bookingMessage = "Error: \(e.localizedDescription)"
                } else {
                    bookingMessage = "Booked! Saved to Firestore."
                }
            }
        }
    }
}
