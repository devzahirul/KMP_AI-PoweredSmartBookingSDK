import SwiftUI
import FirebaseAuth

struct LoginView: View {
    @State private var email = ""
    @State private var password = ""
    @State private var errorMessage: String?
    @State private var isLoading = false
    
    @ObservedObject var authState: FirebaseAuthState
    let onLoggedIn: () -> Void
    
    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                Text("Sign in to book")
                    .font(.title2)
                    .padding(.top, 48)
                
                TextField("Email", text: $email)
                    .textFieldStyle(.roundedBorder)
                    .textContentType(.emailAddress)
                    .autocapitalization(.none)
                    .keyboardType(.emailAddress)
                
                SecureField("Password", text: $password)
                    .textFieldStyle(.roundedBorder)
                    .textContentType(.password)
                
                if let msg = errorMessage {
                    Text(msg)
                        .font(.caption)
                        .foregroundStyle(.red)
                }
                
                Button("Sign In") { signIn() }
                    .buttonStyle(.borderedProminent)
                    .disabled(isLoading)
                
                Button("Sign Up") { signUp() }
                    .buttonStyle(.bordered)
                    .disabled(isLoading)
                
                Text("Sign in with Firebase, or use Skip to try without an account.")
                    .font(.caption2)
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                
                Button("Skip (demo)") {
                    authState.setDemoUser(AppUser(uid: "demo", email: "demo@local"))
                }
                .buttonStyle(.bordered)
                .disabled(isLoading)
                
                if isLoading {
                    ProgressView()
                        .padding()
                }
            }
            .padding(24)
        }
    }
    
    private func signIn() {
        guard !email.isEmpty, !password.isEmpty else {
            errorMessage = "Enter email and password"
            return
        }
        errorMessage = nil
        isLoading = true
        Auth.auth().signIn(withEmail: email, password: password) { [self] result, error in
            DispatchQueue.main.async {
                isLoading = false
                if let e = error {
                    errorMessage = e.localizedDescription
                } else {
                    onLoggedIn()
                }
            }
        }
    }
    
    private func signUp() {
        guard !email.isEmpty, !password.isEmpty else {
            errorMessage = "Enter email and password"
            return
        }
        guard password.count >= 6 else {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        errorMessage = nil
        isLoading = true
        Auth.auth().createUser(withEmail: email, password: password) { [self] result, error in
            DispatchQueue.main.async {
                isLoading = false
                if let e = error {
                    errorMessage = e.localizedDescription
                } else {
                    onLoggedIn()
                }
            }
        }
    }
}
