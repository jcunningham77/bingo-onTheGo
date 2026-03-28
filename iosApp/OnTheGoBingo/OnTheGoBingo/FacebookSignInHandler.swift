//
//  FacebookSignInHandler.swift
//  OnTheGoBingo
//

import AuthenticationServices
import ComposeApp

class FacebookSignInHandler: NSObject, ASWebAuthenticationPresentationContextProviding {

    // Must be retained for the duration of the auth session
    private var authSession: ASWebAuthenticationSession?
    private weak var presentationAnchor: ASPresentationAnchor?

    init(presentationAnchor: ASPresentationAnchor) {
        self.presentationAnchor = presentationAnchor
    }

    func startSignIn() {
        guard let supabaseUrl = Bundle.main.infoDictionary?["SUPABASE_URL"] as? String,
              !supabaseUrl.isEmpty else {
            NSLog("FacebookSignInHandler: SUPABASE_URL not found in Info.plist")
            return
        }

        let redirectUri = "com.otg.bingo://oauth/callback"
        guard let encodedRedirect = redirectUri.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let authUrl = URL(string: "\(supabaseUrl)/auth/v1/authorize?provider=facebook&redirect_to=\(encodedRedirect)") else {
            NSLog("FacebookSignInHandler: failed to build auth URL")
            return
        }

        let session = ASWebAuthenticationSession(
            url: authUrl,
            callbackURLScheme: "com.otg.bingo"
        ) { [weak self] callbackUrl, error in
            if let error = error {
                NSLog("FacebookSignInHandler: auth session error - \(error)")
                return
            }
            guard let url = callbackUrl else { return }
            self?.handleCallback(url: url)
        }

        session.presentationContextProvider = self
        // false = share cookies with Safari so users already logged into FB don't re-authenticate
        session.prefersEphemeralWebBrowserSession = false
        authSession = session
        session.start()
    }

    private func handleCallback(url: URL) {
        guard let fragment = url.fragment else {
            NSLog("FacebookSignInHandler: callback URL has no fragment")
            return
        }

        var params: [String: String] = [:]
        for pair in fragment.split(separator: "&") {
            let parts = pair.split(separator: "=", maxSplits: 1)
            if parts.count == 2 {
                params[String(parts[0])] = String(parts[1]).removingPercentEncoding ?? String(parts[1])
            }
        }

        guard let accessToken = params["access_token"] else {
            NSLog("FacebookSignInHandler: callback missing access_token")
            return
        }

        let refreshToken: String? = params["refresh_token"]
        let expiresIn: Int64 = Int64(params["expires_in"] ?? "3600") ?? 3600

        MainViewControllerKt.signInWithFacebookOAuthCallback(
            accessToken: accessToken,
            refreshToken: refreshToken,
            expiresIn: expiresIn
        )
    }

    // MARK: - ASWebAuthenticationPresentationContextProviding

    func presentationAnchor(for session: ASWebAuthenticationSession) -> ASPresentationAnchor {
        if let anchor = presentationAnchor { return anchor }
        guard let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
              let window = windowScene.windows.first else {
            return UIWindow()
        }
        return window
    }
}
