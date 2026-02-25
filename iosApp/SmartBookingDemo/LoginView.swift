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
        ZStack {
            Color(UIColor.systemGroupedBackground)
                .ignoresSafeArea()
            
            ScrollView {
                VStack(spacing: 32) {
                    
                    VStack(spacing: 8) {
                        Image(systemName: "calendar.badge.clock")
                            .resizable()
                            .scaledToFit()
                            .frame(width: 80, height: 80)
                            .foregroundColor(.accentColor)
                            .padding(.top, 40)
                        
                        Text("SmrtBooking")
                            .font(.system(size: 32, weight: .bold, design: .rounded))
                            .foregroundColor(.primary)
                        
                        Text("Your AI-powered scheduling assistant")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                    
                    VStack(spacing: 20) {
                        VStack(alignment: .leading, spacing: 16) {
                            Text("Sign in to continue")
                                .font(.title3.weight(.semibold))
                                .padding(.bottom, 4)
                            
                            VStack(spacing: 16) {
                                HStack {
                                    Image(systemName: "envelope.fill")
                                        .foregroundColor(.secondary)
                                        .frame(width: 20)
                                    TextField("Email Address", text: $email)
                                        .textContentType(.emailAddress)
                                        .textInputAutocapitalization(.never)
                                        .keyboardType(.emailAddress)
                                        .autocorrectionDisabled()
                                }
                                .padding()
                                .background(Color(UIColor.secondarySystemGroupedBackground))
                                .cornerRadius(12)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12)
                                        .stroke(Color.secondary.opacity(0.2), lineWidth: 1)
                                )
                                
                                HStack {
                                    Image(systemName: "lock.fill")
                                        .foregroundColor(.secondary)
                                        .frame(width: 20)
                                    SecureField("Password", text: $password)
                                        .textContentType(.password)
                                }
                                .padding()
                                .background(Color(UIColor.secondarySystemGroupedBackground))
                                .cornerRadius(12)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12)
                                        .stroke(Color.secondary.opacity(0.2), lineWidth: 1)
                                )
                            }
                            
                            if let msg = errorMessage {
                                Text(msg)
                                    .font(.caption.weight(.medium))
                                    .foregroundColor(.white)
                                    .padding(.vertical, 8)
                                    .padding(.horizontal, 12)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                    .background(Color.red.opacity(0.8))
                                    .cornerRadius(8)
                            }
                        }
                        .padding(24)
                        .background(Color(UIColor.secondarySystemGroupedBackground))
                        .cornerRadius(20)
                        .shadow(color: Color.black.opacity(0.05), radius: 10, x: 0, y: 5)
                        
                        VStack(spacing: 12) {
                            Button(action: signIn) {
                                HStack {
                                    if isLoading {
                                        ProgressView()
                                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                            .padding(.trailing, 8)
                                    }
                                    Text("Sign In")
                                        .font(.headline)
                                }
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(Color.accentColor)
                                .foregroundColor(.white)
                                .cornerRadius(12)
                            }
                            .disabled(isLoading)
                            
                            Button(action: signUp) {
                                Text("Create Account")
                                    .font(.headline)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 14)
                                    .background(Color(UIColor.secondarySystemGroupedBackground))
                                    .foregroundColor(.accentColor)
                                    .cornerRadius(12)
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 12)
                                            .stroke(Color.accentColor.opacity(0.5), lineWidth: 1)
                                    )
                            }
                            .disabled(isLoading)
                        }
                        
                        Divider()
                            .padding(.vertical, 8)
                        
                        VStack(spacing: 8) {
                            Text("Want to try without an account?")
                                .font(.caption)
                                .foregroundColor(.secondary)
                            
                            Button(action: {
                                authState.setDemoUser(AppUser(uid: "demo", email: "demo@local"))
                            }) {
                                Text("Skip (Demo Mode)")
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundColor(.primary)
                                    .padding(.vertical, 10)
                                    .padding(.horizontal, 20)
                                    .background(Color.secondary.opacity(0.1))
                                    .cornerRadius(8)
                            }
                            .disabled(isLoading)
                        }
                    }
                    .padding(.horizontal, 24)
                }
            }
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
