import SwiftUI
import SmartBookingSDK
import FirebaseAuth
import FirebaseCore
import FirebaseFirestore

struct MainView: View {
    let user: AppUser
    let onSignOut: () -> Void
    
    @State private var inputText = ""
    @State private var resultText = ""
    @State private var bookingMessage: String?
    @State private var isLoading = false
    
    private let sdk = SmartBookingSDK.companion.createDefault()
    private let firestore = Firestore.firestore()
    
    var body: some View {
        NavigationView {
            ZStack {
                Color(UIColor.systemGroupedBackground)
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 24) {
                        
                        // User Profile Card
                        HStack(spacing: 16) {
                            Circle()
                                .fill(Color.accentColor.opacity(0.2))
                                .frame(width: 56, height: 56)
                                .overlay(
                                    Image(systemName: "person.fill")
                                        .font(.title2)
                                        .foregroundColor(.accentColor)
                                )
                            
                            VStack(alignment: .leading, spacing: 4) {
                                Text("Welcome back,")
                                    .font(.subheadline)
                                    .foregroundColor(.secondary)
                                Text(user.email ?? "User")
                                    .font(.headline)
                                    .fontWeight(.bold)
                            }
                            
                            Spacer()
                            
                            Button(action: onSignOut) {
                                Image(systemName: "rectangle.portrait.and.arrow.right")
                                    .font(.system(size: 20, weight: .semibold))
                                    .foregroundColor(.red)
                                    .padding(8)
                                    .background(Color.red.opacity(0.1))
                                    .clipShape(Circle())
                            }
                        }
                        .padding(20)
                        .background(Color(UIColor.secondarySystemGroupedBackground))
                        .cornerRadius(20)
                        .shadow(color: Color.black.opacity(0.03), radius: 8, x: 0, y: 4)
                        
                        // Smart Assistant Card
                        VStack(alignment: .leading, spacing: 16) {
                            HStack {
                                Image(systemName: "sparkles")
                                    .foregroundColor(.accentColor)
                                Text("Smart Assistant")
                                    .font(.title3)
                                    .fontWeight(.semibold)
                            }
                            
                            Text("Describe your appointment in natural language and we'll handle the rest.")
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                            
                            HStack {
                                TextField("e.g. Haircut tomorrow at 4 PM", text: $inputText, axis: .vertical)
                                    .lineLimit(1...4)
                                    .padding(16)
                                    .background(Color(UIColor.systemBackground))
                                    .cornerRadius(12)
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 12)
                                            .stroke(Color.secondary.opacity(0.2), lineWidth: 1)
                                    )
                                
                                Button(action: {
                                    // Placeholder for voice interaction if needed
                                }) {
                                    Image(systemName: "mic.fill")
                                        .font(.title2)
                                        .foregroundColor(.white)
                                        .padding(14)
                                        .background(Color.accentColor)
                                        .clipShape(Circle())
                                }
                                .shadow(color: Color.accentColor.opacity(0.3), radius: 5, x: 0, y: 3)
                            }
                            
                            HStack(spacing: 12) {
                                Button(action: parse) {
                                    Text("Analyze")
                                        .font(.subheadline.weight(.semibold))
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 14)
                                        .background(Color(UIColor.systemBackground))
                                        .foregroundColor(.accentColor)
                                        .cornerRadius(12)
                                        .overlay(
                                            RoundedRectangle(cornerRadius: 12)
                                                .stroke(Color.accentColor.opacity(0.5), lineWidth: 1)
                                        )
                                }
                                
                                Button(action: book) {
                                    HStack {
                                        if isLoading {
                                            ProgressView()
                                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                                .padding(.trailing, 4)
                                        }
                                        Text("Book Now")
                                            .font(.subheadline.weight(.semibold))
                                    }
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 14)
                                    .background(Color.accentColor)
                                    .foregroundColor(.white)
                                    .cornerRadius(12)
                                }
                                .disabled(isLoading || inputText.isEmpty)
                                .opacity((isLoading || inputText.isEmpty) ? 0.6 : 1.0)
                            }
                            
                            if let msg = bookingMessage {
                                let isError = msg.lowercased().contains("error") || msg.lowercased().contains("no date")
                                HStack(alignment: .top) {
                                    Image(systemName: isError ? "exclamationmark.triangle.fill" : "checkmark.circle.fill")
                                        .foregroundColor(isError ? .red : .green)
                                    Text(msg)
                                        .font(.subheadline)
                                        .foregroundColor(isError ? .red : .green)
                                        .fixedSize(horizontal: false, vertical: true)
                                }
                                .padding()
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .background(isError ? Color.red.opacity(0.1) : Color.green.opacity(0.1))
                                .cornerRadius(12)
                            }
                        }
                        .padding(20)
                        .background(Color(UIColor.secondarySystemGroupedBackground))
                        .cornerRadius(20)
                        .shadow(color: Color.black.opacity(0.03), radius: 8, x: 0, y: 4)
                        
                        // Output Card
                        if !resultText.isEmpty {
                            VStack(alignment: .leading, spacing: 12) {
                                Text("AI Interpretation")
                                    .font(.subheadline)
                                    .fontWeight(.bold)
                                    .foregroundColor(.accentColor)
                                    .textCase(.uppercase)
                                
                                Text(resultText)
                                    .font(.system(.subheadline, design: .monospaced))
                                    .padding(16)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                    .background(Color(UIColor.systemBackground))
                                    .cornerRadius(12)
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 12)
                                            .stroke(Color.secondary.opacity(0.1), lineWidth: 1)
                                    )
                            }
                            .padding(20)
                            .background(Color(UIColor.secondarySystemGroupedBackground))
                            .cornerRadius(20)
                            .shadow(color: Color.black.opacity(0.03), radius: 8, x: 0, y: 4)
                        }
                    }
                    .padding(20)
                }
            }
            .navigationTitle("SmrtBooking")
            .navigationBarTitleDisplayMode(.inline)
        }
    }
    
    private func parse() {
        let parsed = sdk.parse(input: inputText.isEmpty ? "Book a haircut for tomorrow at 4 PM" : inputText)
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
        let inputToParse = inputText.isEmpty ? "Book a haircut for tomorrow at 4 PM" : inputText
        let parsed = sdk.parse(input: inputToParse)
        guard let instant = parsed.instant else {
            bookingMessage = "No date/time in the phrase. Try e.g. 'tomorrow at 4 PM'."
            return
        }
        bookingMessage = nil
        guard FirebaseApp.app() != nil else {
            bookingMessage = "Error: Add GoogleService-Info.plist and enable Firestore to save bookings."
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
        firestore.collection("appointments").document(appointmentId).setData(data) { error in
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
