import SwiftUI
import WebKit

private let iosLimitation = "В iOS-версии можно просматривать серверы и кабинет. VPN-туннель и системные функции Android недоступны."

struct CompanionShell: View {
    @State private var servers: [String] = []
    @State private var account = false
    @State private var notice = false

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 10) {
                Image(systemName: "info.circle").accessibilityHidden(true)
                Text("iOS-компаньон · без VPN").font(.footnote.weight(.semibold))
                Spacer()
                Button("Подписка") { account = true }.font(.footnote.weight(.semibold))
            }
            .padding(.horizontal, 16).padding(.vertical, 11)
            .background(.regularMaterial)
            InterfaceView(servers: servers, handle: { event in
                switch event {
                case "renew", "restore", "sync", "account", "login", "refresh": account = true
                case "toggle", "disconnect", "updateInstall", "download", "systemVpn": notice = true
                default: break
                }
            })
        }
        .sheet(isPresented: $account) {
            NavigationStack {
                Home(onServers: { values in servers = values; account = false })
                    .toolbar {
                        ToolbarItem(placement: .cancellationAction) { Button("Закрыть") { account = false } }
                    }
            }
        }
        .alert("Функция недоступна на iOS", isPresented: $notice) {
            Button("Понятно", role: .cancel) {}
        } message: { Text(iosLimitation) }
    }
}

private struct InterfaceView: UIViewRepresentable {
    let servers: [String]
    let handle: (String) -> Void

    func makeCoordinator() -> Coordinator { Coordinator(handle: handle) }
    func makeUIView(context: Context) -> WKWebView {
        let c = WKUserContentController()
        c.add(context.coordinator, name: "companion")
        c.addUserScript(WKUserScript(source: """
            window.fetch = undefined;
            window.OneRBridge = {postMessage: value => {
                if(typeof value !== 'string' || value.length > 65536) return;
                window.webkit.messageHandlers.companion.postMessage(value);
            }};
            """, injectionTime: .atDocumentStart, forMainFrameOnly: true))
        let config = WKWebViewConfiguration()
        config.userContentController = c
        config.websiteDataStore = .nonPersistent()
        let view = WKWebView(frame: .zero, configuration: config)
        view.navigationDelegate = context.coordinator
        view.isOpaque = false
        if let page = Bundle.main.url(forResource: "Setup", withExtension: "html") {
            context.coordinator.page = page
            view.loadFileURL(page, allowingReadAccessTo: page)
        }
        return view
    }

    func updateUIView(_ view: WKWebView, context: Context) {
        let c = context.coordinator
        c.handle = handle
        guard c.serverNames != servers else { return }
        c.serverNames = servers
        if c.ready { c.render(view) }
    }

    static func dismantleUIView(_ view: WKWebView, coordinator: Coordinator) {
        view.configuration.userContentController.removeScriptMessageHandler(forName: "companion")
        view.navigationDelegate = nil
    }

    final class Coordinator: NSObject, WKScriptMessageHandler, WKNavigationDelegate {
        var handle: (String) -> Void
        var page: URL?
        var serverNames = [String]()
        var ready = false
        init(handle: @escaping (String) -> Void) { self.handle = handle }

        func webView(_ view: WKWebView, decidePolicyFor navigation: WKNavigationAction,
                     decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
            let url = navigation.request.url
            decisionHandler(navigation.targetFrame?.isMainFrame == true &&
                url?.isFileURL == true && url?.standardizedFileURL == page?.standardizedFileURL ? .allow : .cancel)
        }

        func webView(_ view: WKWebView, didFinish navigation: WKNavigation!) {
            ready = true
            render(view)
        }

        func render(_ view: WKWebView) {
            let theme = UserDefaults.standard.string(forKey: "companion.web.theme") ?? "dark"
            let data = ["Автоматический сервер"] + serverNames.prefix(1000).map { String($0.prefix(160)) }
            view.callAsyncJavaScript("""
                feedRequested = true;
                setPhoneBuild('2.0.19');
                applyPhoneTheme(tone);
                profile(list, '', true);
                statusChanged(false, 'iOS-компаньон · VPN недоступен');
                """, arguments: ["tone":theme,"list":data], in: nil, in: .page) { result in
                if case .failure(let error) = result { NSLog("OneR companion UI: %@", error.localizedDescription) }
            }
        }

        func userContentController(_ controller: WKUserContentController, didReceive message: WKScriptMessage) {
            guard message.name == "companion", message.frameInfo.isMainFrame,
                  message.webView?.url?.standardizedFileURL == page?.standardizedFileURL,
                  let string = message.body as? String, string.utf8.count < 65536,
                  let data = string.data(using: .utf8),
                  let dict = (try? JSONSerialization.jsonObject(with: data)) as? [String:Any],
                  let action = dict["action"] as? String else { return }
            if action == "appearance",
               let code = (dict["code"] as? String)?.data(using: .utf8),
               let options = (try? JSONSerialization.jsonObject(with: code)) as? [String:String],
               let theme = options["theme"], ["light","dark","amoled","matrix","pickme"].contains(theme) {
                UserDefaults.standard.set(theme, forKey: "companion.web.theme")
                return
            }
            if action == "restore" { return }
            if ["toggle","disconnect"].contains(action), let web = message.webView {
                web.evaluateJavaScript("statusChanged(false, 'iOS-компаньон · VPN недоступен')")
            }
            if ["renew","sync","account","login","refresh","toggle","disconnect","updateInstall","download","systemVpn"].contains(action) {
                DispatchQueue.main.async { self.handle(action) }
            }
        }
    }
}
