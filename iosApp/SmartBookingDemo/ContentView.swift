import SwiftUI
import SmartBookingSDK
import FirebaseAuth

struct ContentView: View {
    @StateObject private var authState = FirebaseAuthState()
    
    var body: some View {
        Group {
            if let user = authState.currentUser ?? authState.demoUser {
                MainView(user: user, onSignOut: authState.signOut)
            } else {
                LoginView(authState: authState, onLoggedIn: authState.refresh)
            }
        }
        .onAppear { authState.refresh() }
    }
}

/// Logged-in user (from Firebase or demo).
struct AppUser {
    let uid: String
    let email: String?
}

final class FirebaseAuthState: ObservableObject {
    @Published var currentUser: AppUser?
    @Published var demoUser: AppUser?
    private var authListener: AuthStateDidChangeListenerHandle?
    
    init() {
        authListener = Auth.auth().addStateDidChangeListener { [weak self] _, firebaseUser in
            DispatchQueue.main.async {
                self?.currentUser = firebaseUser.map { AppUser(uid: $0.uid, email: $0.email) }
            }
        }
    }
    
    deinit {
        if let handle = authListener {
            Auth.auth().removeStateDidChangeListener(handle)
        }
    }
    
    func refresh() {
        currentUser = Auth.auth().currentUser.map { AppUser(uid: $0.uid, email: $0.email) }
    }
    
    func setDemoUser(_ user: AppUser) {
        demoUser = user
    }
    
    func signOut() {
        try? Auth.auth().signOut()
        currentUser = nil
        demoUser = nil
    }
}
