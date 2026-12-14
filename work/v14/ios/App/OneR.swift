import SwiftUI
import SafariServices

struct Account: UIViewControllerRepresentable {
    let url: URL
    func makeUIViewController(context: Context) -> SFSafariViewController { SFSafariViewController(url: url) }
    func updateUIViewController(_ controller: SFSafariViewController, context: Context) {}
}
struct Profile: Decodable {
    struct Node: Decodable { let server: String?; let tag: String? }
    let outbounds: [Node]
}
@main struct OneR: App {
    var body: some Scene { WindowGroup { Home().preferredColorScheme(.dark) } }
}
struct Home: View {
    @State private var link = ""
    @State private var nodes = [String]()
    @State private var showAccount = false
    @State private var loading = false
    @State private var status = "Вставьте ссылку подписки OneR"
    @State private var file: URL?
    var url: URL? {
        guard link.range(of: #"^https://sub\.onermain\.ru/sub/[A-Za-z0-9_-]{10,256}\z"#, options: .regularExpression) != nil else { return nil }
        return URL(string: link)
    }
    var body: some View {
        ZStack {
            LinearGradient(colors: [.black,.indigo.opacity(0.35),.black], startPoint: .topLeading, endPoint: .bottomTrailing).ignoresSafeArea()
            ScrollView {
                VStack(spacing: 16) {
                    Image("OneR").resizable().scaledToFit().frame(height: 190).clipShape(RoundedRectangle(cornerRadius: 38))
                    Text("Моя подписка").font(.title.bold())
                    SecureField("Ссылка подписки", text: $link).textInputAutocapitalization(.never).autocorrectionDisabled().padding().background(.thinMaterial,in: Capsule()).disabled(loading).onChange(of: link) { nodes = []; file = nil; status = "Обновите список серверов" }
                    Text(status).foregroundStyle(.secondary)
                    ForEach(nodes.indices,id: \.self) { i in
                        Label(nodes[i],systemImage:"globe").frame(maxWidth:.infinity,alignment:.leading).padding().background(.ultraThinMaterial,in:RoundedRectangle(cornerRadius:20))
                    }
                    if let file { ShareLink("Поделиться журналом",item:file) }
                }.padding()
            }
        }.safeAreaInset(edge:.bottom) {
            HStack {
                Button("Серверы") { Task { await refresh() } }.buttonStyle(.borderedProminent)
                Button("Кабинет") { showAccount = true }
            }.disabled(url == nil || loading).padding().background(.regularMaterial,in:Capsule())
        }.tint(.purple).sheet(isPresented:$showAccount) { if let url { Account(url:url) } }
    }
    @MainActor func refresh() async {
        guard let url else { return }
        loading = true
        defer { loading = false }
        do {
            var req = URLRequest(url:url.appending(queryItems:[URLQueryItem(name:"format",value:"singbox")]))
            req.setValue("OneR/1.3 (iOS; sing-box)",forHTTPHeaderField:"User-Agent")
            let session = URLSession(configuration:.ephemeral)
            defer { session.invalidateAndCancel() }
            let (data,response) = try await session.data(for:req)
            guard (response as? HTTPURLResponse)?.statusCode == 200,response.url?.host == url.host else { throw URLError(.badServerResponse) }
            nodes = try JSONDecoder().decode(Profile.self,from:data).outbounds.compactMap { $0.server == nil ? nil : $0.tag }
            status = "Серверов в подписке · \(nodes.count)"
        } catch { nodes = []; status = "Не удалось загрузить список" }
        let target = FileManager.default.temporaryDirectory.appendingPathComponent("OneR.txt")
        do { try "OneR iOS 1.3\n\(Date())\n\(status)".write(to:target,atomically:true,encoding:.utf8); file = target } catch { file = nil }
    }
}
