import SwiftUI

@main struct DarfinLingoApp: App {
    @StateObject private var store = StudyStore()
    @StateObject private var audio = VoicePlayer()
    var body: some Scene {
        WindowGroup { RootView().environmentObject(store).environmentObject(audio).tint(.jungle) }
    }
}
enum MainTab: String, CaseIterable {
    case home = "Beranda", learn = "Belajar", dictionary = "Kamus", audio = "Audio"
    var icon: String { switch self { case .home: return "house.fill"; case .learn: return "book.fill"; case .dictionary: return "text.magnifyingglass"; case .audio: return "headphones" } }
}
struct RootView: View {
    @EnvironmentObject var store: StudyStore
    @EnvironmentObject var audio: VoicePlayer
    @State private var tab: MainTab = .home
    @State private var languages = false
    @State private var info = false
    @State private var lesson: Lesson?
    @Environment(\.accessibilityReduceMotion) var reduced
    var body: some View {
        ZStack {
            AmbientBackground()
            if let course = store.course {
                TabView(selection:$tab) {
                    ForEach(MainTab.allCases,id:\.self) { t in
                        ZStack {
                            AmbientBackground()
                            VStack(spacing:0) {
                                header(course)
                                ScrollView {
                                    VStack(alignment:.leading,spacing:20) {
                                        switch t {
                                        case .home: home(course)
                                        case .learn: learn(course)
                                        case .dictionary: WordsView(course:course,onlyAudio:false)
                                        case .audio: WordsView(course:course,onlyAudio:true,onListening:{ start(.listening) })
                                        }
                                    }.padding(.horizontal,18).padding(.top,12).padding(.bottom,28).frame(maxWidth:760)
                                    .frame(maxWidth:.infinity)
                                }.scrollIndicators(.hidden)
                            }
                        }.tabItem { Label(t.rawValue,systemImage:t.icon) }.tag(t)
                    }
                }.onChange(of:tab) { _,_ in audio.stop() }
            } else {
                VStack(spacing:18) {
                    Wowo(mood:"think",size:130)
                    Text("Materi belum dapat dibuka").font(.title2.bold())
                    FilledButton(title:"Coba lagi",icon:"arrow.clockwise") { store.reload() }
                }.padding(24)
            }
        }
        .sheet(isPresented:$languages) { LanguagesView { c in store.choose(c); audio.stop(); tab = .learn; languages=false } }
        .sheet(isPresented:$info) { AboutView() }
        .fullScreenCover(item:$lesson,onDismiss:{audio.stop()}) { lesson in
            QuizView(lesson:lesson).environmentObject(store).environmentObject(audio)
        }
    }
    func header(_ course: Course) -> some View {
        HStack(spacing:10) {
            Image("wowo").resizable().scaledToFit().frame(width:39,height:39).accessibilityHidden(true)
            Text("DarfinLingo").font(.system(.title3,design:.rounded,weight:.heavy)).lineLimit(1).minimumScaleFactor(0.75)
            Spacer(minLength:4)
            Button {
                languages=true
            } label: {
                HStack(spacing:6) { Text(course.glyph).font(.caption.bold()).foregroundStyle(Color.jungle).padding(7).background(Color(hex:course.color),in:RoundedRectangle(cornerRadius:9)); Text(course.name).font(.subheadline.weight(.semibold)).lineLimit(1); Image(systemName:"chevron.down").font(.caption2.weight(.bold)) }
                    .padding(.trailing,9).padding(4).background(.regularMaterial,in:Capsule())
            }.buttonStyle(PressScale()).accessibilityLabel("Ganti bahasa, \(course.name)")
            Button { info=true } label: { Image(systemName:"slider.horizontal.3").font(.system(size:17,weight:.semibold)).frame(width:38,height:38).background(.regularMaterial,in:Circle()) }.buttonStyle(PressScale()).accessibilityLabel("Pengaturan dan informasi")
        }.padding(.horizontal,18).padding(.vertical,10).background(.ultraThinMaterial)
    }
    func start(_ mode: PracticeMode, pool: [Word]? = nil, size: Int = 8) {
        guard let c=store.course else { return }
        let base=pool ?? store.words
        let selected=base.filter { w in
            switch mode {
            case .listening: return VoicePlayer.available(w,c)
            case .typing: return w.typedEligible == true
            case .review: return store.data.missed.contains(w.id)
            case .revision: return store.data.due(w)
            case .quiz: return true
            }
        }.shuffled().prefix(size)
        guard !selected.isEmpty else { return }
        audio.stop(); lesson=Lesson(mode:mode,language:c,words:Array(selected))
    }
    func home(_ course: Course) -> some View {
        VStack(alignment:.leading,spacing:20) {
            Text("Halo, pembelajar!").font(.system(.largeTitle,design:.rounded,weight:.bold))
            VStack(alignment:.leading,spacing:16) {
                HStack(alignment:.center,spacing:8) {
                    VStack(alignment:.leading,spacing:9) {
                        Label("KELAS AKTIF",systemImage:"circle.fill").font(.caption2.weight(.bold)).foregroundStyle(Color.lime)
                        Text("Bahasa \(course.name)").font(.system(.largeTitle,design:.rounded,weight:.heavy)).foregroundStyle(.white)
                            .minimumScaleFactor(0.65)
                        Text(course.native).font(.subheadline.weight(.medium)).foregroundStyle(.white.opacity(0.78))
                        Text("\(store.learnedCount) dari \(store.words.count) dipelajari").font(.footnote).foregroundStyle(.white.opacity(0.8))
                    }.frame(maxWidth:.infinity,alignment:.leading)
                    Wowo(mood:"happy",size:112)
                }
                ProgressView(value:Double(store.learnedCount),total:Double(max(store.words.count,1))).tint(.lime)
                Button { start(.quiz) } label: {
                    HStack { Spacer(); Text("Mulai belajar").font(.headline); Image(systemName:"arrow.right").font(.subheadline.weight(.bold)); Spacer() }
                        .padding(.vertical,15).foregroundStyle(Color.jungle).background(Color.lime,in:RoundedRectangle(cornerRadius:17))
                }.buttonStyle(PressScale())
            }.padding(20)
            .background {
                ZStack {
                    LinearGradient(colors:[Color(red:0.03,green:0.27,blue:0.22),Color.jungle,Color(red:0.1,green:0.48,blue:0.35)],startPoint:.topLeading,endPoint:.bottomTrailing)
                    Circle().strokeBorder(.white.opacity(0.11),lineWidth:1).frame(width:218).offset(x:110,y:-60)
                    Circle().strokeBorder(.white.opacity(0.09),lineWidth:1).frame(width:260).offset(x:110,y:-60)
                }.clipShape(RoundedRectangle(cornerRadius:30))
            }.overlay(RoundedRectangle(cornerRadius:30).strokeBorder(.white.opacity(0.12),lineWidth:1))
            .shadow(color:.jungle.opacity(0.2),radius:18,x:0,y:10)
            HStack(spacing:9) {
                StatTile(icon:"bolt.fill",value:"\(store.data.xp)",title:"Total XP",tint:.orange)
                StatTile(icon:"checkmark.seal.fill",value:"\(store.data.sessions)",title:"Sesi",tint:.mintGlow)
                StatTile(icon:"book.closed.fill",value:"\(store.data.learned.count)",title:"Kata",tint:.blue)
            }
            Glass {
                VStack(alignment:.leading,spacing:12) {
                    HStack {
                        VStack(alignment:.leading,spacing:4) { Text("Target harian").font(.headline); Text("\(store.data.todayXP) dari 30 XP").font(.subheadline).foregroundStyle(.secondary) }
                        Spacer()
                        ZStack { Circle().stroke(.secondary.opacity(0.15),lineWidth:7); Circle().trim(from:0,to:min(1,Double(store.data.todayXP)/30)).stroke(Color.mintGlow,style:StrokeStyle(lineWidth:7,lineCap:.round)).rotationEffect(.degrees(-90)); Image(systemName:"target").foregroundStyle(.secondary) }.frame(width:52,height:52)
                    }
                    FilledButton(title:"Tantangan 5 soal",icon:"sparkles") { start(.quiz,size:5) }
                }
            }
            Text("Jelajahi Nusantara").font(.title2.bold())
            if let w=store.courses.first(where:{$0.id=="wakatobi"}) {
                Button {
                    store.choose(w); tab = .learn
                } label: {
                    Glass {
                        HStack(spacing:13) {
                            LanguageBadge(course:w)
                            VStack(alignment:.leading,spacing:4) { Text("Wakatobi").font(.headline); Text("Popalia, kelompok utara dan selatan").font(.caption).foregroundStyle(.secondary); Text("\(w.items.count) entri riset").font(.caption.weight(.medium)).foregroundStyle(.secondary) }
                            Spacer(); Image(systemName:"chevron.right").foregroundStyle(.secondary)
                        }.frame(maxWidth:.infinity,alignment:.leading).foregroundStyle(.primary)
                    }
                }.buttonStyle(PressScale())
            }
            FilledButton(title:"Jelajahi \(store.courses.count) bahasa",icon:"globe.asia.australia.fill",primary:false) { languages=true }
        }
    }
    func learn(_ course: Course) -> some View {
        let missed=store.words.filter { store.data.missed.contains($0.id) }.count
        let due=store.words.filter { store.data.due($0) }.count
        let audioCount=store.words.filter { VoicePlayer.available($0,course) }.count
        let grouped=Dictionary(grouping:store.words,by:{$0.topicName})
        return VStack(alignment:.leading,spacing:19) {
            Text("Belajar \(course.name)").font(.system(.largeTitle,design:.rounded,weight:.bold))
            Text(course.description).font(.subheadline).foregroundStyle(.secondary)
            if course.varieties.count>1 { VarietyPicker(course:course) }
            Glass {
                VStack(alignment:.leading,spacing:12) {
                    HStack { Text("Tingkat kuis").font(.headline); Spacer(); Image(systemName:"brain.head.profile").foregroundStyle(.secondary) }
                    Picker("Tingkat kuis",selection:$store.data.expert) { Text("Mahir · 4").tag(false); Text("Expert · 6").tag(true) }.pickerStyle(.segmented)
                    FilledButton(title:"Mulai kuis",icon:"arrow.right") { start(.quiz) }
                }
            }
            Text("Mode latihan").font(.title2.bold())
            ForEach([PracticeMode.listening,.typing,.review,.revision]) { mode in
                let count = mode == .listening ? audioCount : mode == .typing ? store.words.filter{$0.typedEligible == true}.count : mode == .review ? missed:due
                Button { start(mode) } label: {
                    Glass(radius:21) {
                        HStack {
                            Image(systemName:mode.icon).font(.title3.weight(.semibold)).foregroundStyle(Color.jungle).frame(width:44,height:44).background(Color.lime.opacity(0.5),in:RoundedRectangle(cornerRadius:14))
                            VStack(alignment:.leading,spacing:4) { Text(mode.rawValue).font(.headline).foregroundStyle(.primary); Text("\(count) entri tersedia").font(.caption).foregroundStyle(.secondary) }
                            Spacer(); Image(systemName:"chevron.right").foregroundStyle(.secondary)
                        }
                    }
                }.buttonStyle(PressScale()).disabled(count==0).opacity(count==0 ? 0.56:1)
            }
            Text("Topik pembelajaran").font(.title2.bold())
            ForEach(grouped.keys.sorted(),id:\.self) { topic in
                if let words = grouped[topic] {
                    let learned=words.filter{store.data.learned.contains($0.id)}.count
                    Button { start(.quiz,pool:words) } label: {
                        Glass(radius:21) {
                            HStack(spacing:13) {
                                Image(systemName:learned==words.count ? "checkmark.seal.fill" : "book.pages").font(.title2).foregroundStyle(Color.mintGlow)
                                VStack(alignment:.leading,spacing:8) {
                                    Text(topic).font(.headline).foregroundStyle(.primary)
                                    ProgressView(value:Double(learned),total:Double(max(1,words.count))).tint(.mintGlow)
                                    Text("\(learned) / \(words.count) dipelajari").font(.caption).foregroundStyle(.secondary)
                                }
                                Image(systemName:"play.circle.fill").font(.title2).foregroundStyle(Color.mintGlow)
                            }
                        }
                    }.buttonStyle(PressScale())
                }
            }
        }
    }
}
struct VarietyPicker: View {
    @EnvironmentObject var store: StudyStore
    let course: Course
    var body: some View {
        Picker("Ragam sumber",selection:$store.variety) {
            Text("Semua ragam").tag(String?.none)
            ForEach(course.varieties,id:\.self) { Text($0).tag(Optional($0)) }
        }.pickerStyle(.menu).frame(maxWidth:.infinity,alignment:.leading).padding(9)
            .background(.regularMaterial,in:RoundedRectangle(cornerRadius:14))
    }
}
struct LanguagesView: View {
    @EnvironmentObject var store: StudyStore
    @Environment(\.dismiss) var dismiss
    @State var query = ""
    @State var filter = "Semua"
    let choose: (Course)->Void
    var body: some View {
        NavigationStack {
            ZStack {
                AmbientBackground()
                ScrollView {
                    VStack(alignment:.leading,spacing:15) {
                        Text("\(store.courses.count) bahasa · \(store.count.formatted()) entri").font(.subheadline).foregroundStyle(.secondary)
                        SearchField(text:$query,placeholder:"Cari bahasa")
                        Picker("Kelompok",selection:$filter) { ForEach(["Semua","Dunia","Nusantara"],id:\.self) { Text($0).tag($0) } }.pickerStyle(.segmented)
                        LazyVStack(spacing:10) {
                            ForEach(store.courses.filter { (filter=="Semua" || $0.group==filter) && (query.isEmpty || "\($0.name) \($0.native)".localizedCaseInsensitiveContains(query)) }) { c in
                                Button { choose(c) } label: {
                                    Glass(radius:20) {
                                        HStack(spacing:13) {
                                            LanguageBadge(course:c)
                                            VStack(alignment:.leading,spacing:5) { Text(c.name).font(.headline).foregroundStyle(.primary); Text("\(c.native) · \(c.items.count) entri").font(.caption).foregroundStyle(.secondary) }
                                            Spacer()
                                            Image(systemName:c.id == store.data.current ? "checkmark.circle.fill":"chevron.right").foregroundStyle(Color.mintGlow)
                                        }
                                    }
                                }.buttonStyle(PressScale())
                            }
                        }
                    }.padding(18).frame(maxWidth:720).frame(maxWidth:.infinity)
                }.scrollDismissesKeyboard(.interactively)
            }.navigationTitle("Pilih bahasa").toolbar { ToolbarItem(placement:.cancellationAction) { Button("Tutup") { dismiss() } } }
        }.presentationDetents([.large]).presentationDragIndicator(.visible)
    }
}
struct AboutView: View {
    @EnvironmentObject var store: StudyStore
    @Environment(\.dismiss) var dismiss
    var body: some View {
        NavigationStack {
            Form {
                Section {
                    HStack { Wowo(mood:"idle",size:64); VStack(alignment:.leading) { Text("DarfinLingo").font(.title2.bold()); Text("Versi \(Bundle.main.object(forInfoDictionaryKey:"CFBundleShortVersionString") as? String ?? "4.4.0")").foregroundStyle(.secondary) } }
                    Toggle("Mode Expert",isOn:$store.data.expert)
                }
                Section("Informasi") {
                    Text("Progres tersimpan di iPhone ini. Gunakan ID aplikasi dan akun signing yang sama saat memperbarui.")
                    Text("Katalog: ABVD, ASJP (CC BY 4.0), NusaX dan NusaX-Lexicon (CC BY-SA). Materi riset regional perlu validasi penutur.")
                    Link("Sumber dan lisensi lengkap",destination:URL(string:"https://darfin-bahasa.pages.dev/#sources")!)
                    Link("Website DarfinLingo",destination:URL(string:"https://darfin-bahasa.pages.dev/")!)
                    Link("Build iOS terbaru",destination:URL(string:"https://darfin-bahasa.pages.dev/ios.html")!)
                }
                Section("Audio") { Text("Audio penutur dan suara AI yang tersedia diputar dari internet. Suara sistem hanya digunakan bila bahasa dan locale cocok.") }
            }.navigationTitle("Pengaturan").toolbar { ToolbarItem(placement:.confirmationAction) { Button("Selesai") { dismiss() } } }
        }
    }
}
