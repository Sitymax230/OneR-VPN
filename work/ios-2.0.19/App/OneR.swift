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
    var body: some Scene { WindowGroup { CompanionShell() } }
}
enum OneRTone: String, CaseIterable {
    case light, dark, amoled, matrix
    var title: String {
        switch self { case .light: return "Светлая"; case .dark: return "Тёмная"; case .amoled: return "AMOLED"; case .matrix: return "Матрица" }
    }
    var colors: [Color] {
        switch self {
        case .light: return [Color(red:0.80,green:0.77,blue:0.97),Color(red:0.83,green:0.92,blue:0.99)]
        case .dark: return [Color(red:0.17,green:0.17,blue:0.35),Color(red:0.035,green:0.08,blue:0.19)]
        case .amoled: return [Color(red:0.09,green:0.07,blue:0.14),.black]
        case .matrix: return [Color(red:0.08,green:0.21,blue:0.14),Color(red:0.014,green:0.035,blue:0.022)]
        }
    }
    var accent: Color { self == .matrix ? .green : .purple }
}
struct Home: View {`n    var onServers: ([String]) -> Void = { _ in }
    private enum Section: String, CaseIterable {
        case profile, servers, home, settings
        var title: String {
            switch self { case .home: return "Главная"; case .servers: return "Серверы"; case .profile: return "Профиль"; case .settings: return "Настройки" }
        }
        var icon: String {
            switch self { case .home: return "house"; case .servers: return "globe"; case .profile: return "person.crop.circle"; case .settings: return "gearshape" }
        }
    }
    @AppStorage("oner.theme") private var themeName = OneRTone.dark.rawValue
    @State private var section = Section.profile
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    private var tone: OneRTone { OneRTone(rawValue: themeName) ?? .dark }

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
            LinearGradient(colors:tone.colors,startPoint:.topLeading,endPoint:.bottomTrailing).ignoresSafeArea()
            ScrollView {
                VStack(alignment:.leading,spacing:16) {
                    Text("OneR VPN").font(.title.bold()).accessibilityAddTraits(.isHeader)
                    switch section {
                    case .home:
                        VStack(spacing:16) {
                            Image("OneRBrand").resizable().scaledToFit().frame(width:142,height:142)
                                .clipShape(RoundedRectangle(cornerRadius:34)).accessibilityHidden(true)
                            Text("OneR для iOS").font(.title2.bold())
                            Text("Просмотр серверов и кабинета. VPN-туннель в этой версии недоступен.")
                                .foregroundStyle(.secondary).multilineTextAlignment(.center)
                            Button("Открыть профиль") { select(.profile) }.buttonStyle(.borderedProminent)
                        }.frame(maxWidth:.infinity).padding(20).glass()
                    case .servers:
                        VStack(alignment:.leading,spacing:14) {
                            Text("Серверы").font(.title2.bold())
                            Text(status).foregroundStyle(.secondary)
                            Button {
                                Task { await refresh() }
                            } label: {
                                if loading { ProgressView().accessibilityLabel("Загрузка серверов") }
                                else { Label("Обновить список",systemImage:"arrow.clockwise") }
                            }.buttonStyle(.borderedProminent).disabled(url == nil || loading)
                        }.frame(maxWidth:.infinity,alignment:.leading).padding(16).glass()
                        LazyVStack(spacing:10) {
                            ForEach(nodes.indices,id:\.self) { i in
                                Label(nodes[i],systemImage:"globe").frame(maxWidth:.infinity,alignment:.leading)
                                    .padding(16).glass()
                            }
                        }
                    case .profile:
                        VStack(alignment:.leading,spacing:14) {
                            Text("Профиль").font(.title2.bold())
                            SecureField("Ссылка подписки",text:$link)
                                .textInputAutocapitalization(.never).autocorrectionDisabled()
                                .textContentType(.URL).keyboardType(.URL)
                                .padding().background(.thinMaterial,in:RoundedRectangle(cornerRadius:16))
                                .disabled(loading).onChange(of:link) {
                                    nodes = []; file = nil; status = "Обновите список серверов"
                                }
                            Button { showAccount = true } label: { Label("Открыть кабинет",systemImage:"person.crop.circle") }
                                .buttonStyle(.borderedProminent).disabled(url == nil || loading)
                        }.frame(maxWidth:.infinity,alignment:.leading).padding(16).glass()
                    case .settings:
                        VStack(alignment:.leading,spacing:14) {
                            Text("Тема и движение").font(.title2.bold())
                            ForEach(OneRTone.allCases,id:\.self) { choice in
                                Button {
                                    withAnimation(reduceMotion ? nil : .easeInOut(duration:0.3)) { themeName = choice.rawValue }
                                } label: {
                                    HStack {
                                        Circle().fill(choice.accent).frame(width:12,height:12)
                                        Text(choice.title); Spacer()
                                        if tone == choice { Image(systemName:"checkmark.circle.fill") }
                                    }.padding(12)
                                }.buttonStyle(.plain)
                                    .accessibilityAddTraits(tone == choice ? .isSelected : [])
                            }
                        }.frame(maxWidth:.infinity,alignment:.leading).padding(16).glass()
                        if let file { ShareLink(item:file) { Label("Поделиться журналом",systemImage:"square.and.arrow.up") }.padding(16).glass() }
                    }
                }.frame(maxWidth:580).padding(16).frame(maxWidth:.infinity)
            }.id(section)
        }.safeAreaInset(edge:.bottom) {
            HStack(spacing:4) {
                ForEach(Section.allCases,id:\.self) { tab in
                    Button { select(tab) } label: {
                        VStack(spacing:5) {
                            Image(systemName:tab.icon).font(.body)
                            Text(tab.title).font(.caption2).lineLimit(1).minimumScaleFactor(0.7)
                        }.frame(maxWidth:.infinity,minHeight:44)
                            .background(section == tab ? tone.accent.opacity(0.25) : .clear,in:Capsule())
                    }.buttonStyle(.plain).accessibilityAddTraits(section == tab ? .isSelected : [])
                }
            }.padding(6).glass(radius:28).padding(.horizontal,16).padding(.bottom,5)
        }.tint(tone.accent)
            .preferredColorScheme(tone == .light ? .light : .dark)
            .sheet(isPresented:$showAccount) { if let url { Account(url:url) } }
    }
    private func select(_ tab: Section) {
        withAnimation(reduceMotion ? nil : .easeInOut(duration:0.3)) { section = tab }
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
            onServers(nodes)
        } catch { nodes = []; status = "Не удалось загрузить список" }
        let target = FileManager.default.temporaryDirectory.appendingPathComponent("OneR.txt")
        do { try "OneR iOS 2.0.19\n\(Date())\n\(status)".write(to:target,atomically:true,encoding:.utf8); file = target } catch { file = nil }
    }
}

private extension View {
    func glass(radius: CGFloat = 24) -> some View {
        background(.thinMaterial,in:RoundedRectangle(cornerRadius:radius))
            .overlay(RoundedRectangle(cornerRadius:radius).strokeBorder(.primary.opacity(0.12),lineWidth:1))
    }
}
