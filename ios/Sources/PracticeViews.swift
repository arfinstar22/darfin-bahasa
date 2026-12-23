import SwiftUI
import UIKit

struct WordsView: View {
    @EnvironmentObject var store: StudyStore
    @EnvironmentObject var audio: VoicePlayer
    let course: Course
    let onlyAudio: Bool
    var onListening: (() -> Void)? = nil
    @State var query = ""
    @State var savedOnly = false
    @State var detail: Word?
    @State var limit = 60
    var filtered: [Word] {
        store.words.filter { w in
            (!onlyAudio || VoicePlayer.available(w,course)) && (!savedOnly || store.data.saved.contains(w.id)) &&
            (query.isEmpty || "\(w.term) \(w.meaning) \(w.roman ?? "") \(w.variety ?? "")".localizedCaseInsensitiveContains(query))
        }
    }
    var body: some View {
        VStack(alignment:.leading,spacing:17) {
            Text(onlyAudio ? "Audio \(course.name)" : "Kamus \(course.name)").font(.system(.largeTitle,design:.rounded,weight:.bold))
            if onlyAudio {
                Glass {
                    VStack(alignment:.leading,spacing:13) {
                        HStack { Wowo(mood:"listen",size:82); VStack(alignment:.leading,spacing:5) { Text("Latihan listening").font(.title3.bold()); Text("Dengarkan suara yang tersedia, lalu pilih arti yang tepat.").font(.caption).foregroundStyle(.secondary) } }
                        FilledButton(title:"Mulai listening",icon:"headphones") { onListening?() }.disabled(!store.words.contains{VoicePlayer.available($0,course)})
                    }
                }
            } else {
                Picker("Kata",selection:$savedOnly) { Text("Semua kata").tag(false); Text("Tersimpan").tag(true) }.pickerStyle(.segmented)
            }
            if course.varieties.count>1 { VarietyPicker(course:course) }
            SearchField(text:$query,placeholder:"Cari kata atau arti")
            Text("\(filtered.count) hasil").font(.footnote).foregroundStyle(.secondary)
            if audio.error { Text(audio.status).font(.caption).foregroundStyle(.red) }
            if filtered.isEmpty {
                Glass { VStack(spacing:8) { Wowo(mood:"think",size:90); Text(onlyAudio && query.isEmpty ? "Audio belum tersedia" : "Belum ada hasil").font(.headline); Text("Coba kata atau ragam lainnya.").font(.caption).foregroundStyle(.secondary) }.frame(maxWidth:.infinity) }
            }
            LazyVStack(spacing:10) {
                ForEach(Array(filtered.prefix(limit))) { word in
                    Glass(radius:19) {
                        HStack(spacing:11) {
                            Button { detail=word } label: {
                                VStack(alignment:.leading,spacing:5) {
                                    Text(word.term).font(.headline).foregroundStyle(.primary)
                                    if let roman=word.roman, !roman.isEmpty { Text(roman).font(.caption).foregroundStyle(.secondary) }
                                    Text(word.meaning).font(.subheadline).foregroundStyle(.secondary)
                                    if let v=word.variety { Text(v).font(.caption2).foregroundStyle(.secondary) }
                                }.frame(maxWidth:.infinity,alignment:.leading)
                            }.buttonStyle(.plain)
                            if VoicePlayer.available(word,course) {
                                Button {
                                    if audio.activeID==word.id { audio.stop() } else { audio.play(word,in:course) }
                                } label: {
                                    Image(systemName:audio.activeID == word.id ? "stop.fill":"speaker.wave.2.fill")
                                        .font(.system(size:16,weight:.semibold)).foregroundStyle(Color.jungle).frame(width:43,height:43)
                                        .background(Color.lime.opacity(0.65),in:Circle())
                                }.buttonStyle(PressScale()).accessibilityLabel("Dengarkan \(word.term)")
                            }
                            if !onlyAudio {
                                Button { store.data.toggleSaved(word) } label: {
                                    Image(systemName:store.data.saved.contains(word.id) ? "star.fill":"star").font(.system(size:18,weight:.semibold)).foregroundStyle(store.data.saved.contains(word.id) ? .orange:.secondary).frame(width:30,height:44)
                                }.buttonStyle(PressScale()).accessibilityLabel("Simpan \(word.term)")
                            }
                        }
                    }
                }
            }
            if limit < filtered.count { FilledButton(title:"Muat lebih banyak",icon:"chevron.down",primary:false) { limit += 60 } }
        }
        .onChange(of:query) { _,_ in limit=60 }
        .onChange(of:course.id) { _,_ in limit=60; query="" }
        .sheet(item:$detail) { DetailView(word:$0,course:course) }
    }
}
struct DetailView: View {
    @EnvironmentObject var store: StudyStore
    @EnvironmentObject var audio: VoicePlayer
    @Environment(\.dismiss) var dismiss
    let word: Word; let course: Course
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment:.leading,spacing:18) {
                    Text(word.term).font(.system(.largeTitle,design:.rounded,weight:.bold))
                    if let roman=word.roman { Text(roman).font(.title3).foregroundStyle(.secondary) }
                    Text(word.meaning).font(.title2.weight(.semibold))
                    Text(word.sourceLabel).font(.caption).foregroundStyle(.secondary)
                    if let note=word.note { Text(note).font(.footnote).foregroundStyle(.secondary) }
                    if VoicePlayer.available(word,course) {
                        FilledButton(title:"Dengarkan",icon:"speaker.wave.2.fill") { audio.play(word,in:course) }
                        FilledButton(title:"Putar pelan · 0,75×",icon:"tortoise.fill",primary:false) { audio.play(word,in:course,slow:true) }
                        if audio.activeID==word.id || audio.error { Text(audio.status).font(.footnote).foregroundStyle(audio.error ? .red:.secondary) }
                        if let clip=word.audio {
                            Text(clip.label).font(.footnote)
                            if let license=clip.license, let value=clip.licenseUrl,let url=URL(string:value),url.scheme=="https" { Link(license,destination:url).font(.footnote) }
                            if let value=clip.sourcePage,let url=URL(string:value),url.scheme=="https" { Link("Sumber audio",destination:url).font(.footnote) }
                        }
                    } else { Text("Audio belum tersedia untuk kata ini.").font(.footnote).foregroundStyle(.secondary) }
                    FilledButton(title:store.data.saved.contains(word.id) ? "Hapus dari tersimpan":"Simpan kata",icon:"star",primary:false) { store.data.toggleSaved(word) }
                }.padding(20).frame(maxWidth:650).frame(maxWidth:.infinity,alignment:.leading)
            }.background(AmbientBackground()).navigationTitle("Detail kata").navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement:.confirmationAction) { Button("Tutup") { dismiss() } } }
        }.onDisappear { audio.stop() }
    }
}
struct QuizView: View {
    @EnvironmentObject var store: StudyStore
    @EnvironmentObject var audio: VoicePlayer
    @Environment(\.dismiss) var dismiss
    @Environment(\.accessibilityReduceMotion) var reduced
    @FocusState private var typingFocus: Bool
    let lesson: Lesson
    @State private var index = 0
    @State private var selected: String?
    @State private var correct = false
    @State private var score = 0
    @State private var combo = 0
    @State private var earned = 0
    @State private var answerText = ""
    @State private var options: [String] = []
    @State private var exit = false
    private var finished: Bool { index >= lesson.words.count }
    private var current: Word { lesson.words[min(index,lesson.words.count-1)] }
    private var listening: Bool { lesson.mode == .listening }
    private var typing: Bool { lesson.mode == .typing }
    var body: some View {
        ZStack {
            AmbientBackground()
            VStack(spacing:0) {
                HStack(spacing:14) {
                    Button { if finished { dismiss() } else { exit=true } } label: { Image(systemName:"xmark").font(.system(size:17,weight:.bold)).frame(width:43,height:43).background(.regularMaterial,in:Circle()) }.accessibilityLabel("Keluar latihan")
                    ProgressView(value:Double(index),total:Double(lesson.words.count)).tint(.mintGlow)
                    Text("\(min(index+1,lesson.words.count))/\(lesson.words.count)").font(.subheadline.monospacedDigit().weight(.semibold))
                }.padding(18).background(.ultraThinMaterial)
                ScrollViewReader { scroll in
                    ScrollView {
                        VStack(alignment:.leading,spacing:15) {
                            Color.clear.frame(height:0).id("top")
                            if finished { result }
                            else {
                                HStack {
                                    Label("\(earned) XP",systemImage:"bolt.fill").foregroundStyle(.orange)
                                    Spacer()
                                    Label("\(combo) beruntun",systemImage:"flame.fill").foregroundStyle(Color.mintGlow)
                                }.font(.subheadline.weight(.semibold))
                                prompt(current)
                                if typing {
                                    TextField("Ketik arti dalam bahasa Indonesia",text:$answerText,axis:.vertical)
                                        .focused($typingFocus).padding(16).background(.regularMaterial,in:RoundedRectangle(cornerRadius:18)).disabled(selected != nil)
                                    if selected==nil { FilledButton(title:"Periksa jawaban",icon:"checkmark") { submit(answerText) }.disabled(answerText.trimmingCharacters(in:.whitespacesAndNewlines).isEmpty) }
                                } else {
                                    ForEach(Array(options.enumerated()),id:\.offset) { pair in
                                        choice(pair.element,index:pair.offset,word:current)
                                    }
                                }
                                if selected != nil { feedback(current).id("feedback") }
                            }
                        }.padding(18).frame(maxWidth:650).frame(maxWidth:.infinity)
                    }.scrollDismissesKeyboard(.interactively)
                    .onChange(of:selected) { _,new in
                        if new != nil {
                            if reduced { scroll.scrollTo("feedback",anchor:.bottom) }
                            else { withAnimation(.spring(response:0.45,dampingFraction:0.86)) { scroll.scrollTo("feedback",anchor:.bottom) } }
                        }
                    }
                    .onChange(of:index) { _,_ in scroll.scrollTo("top",anchor:.top) }
                }
            }
        }.onAppear { prepare() }
            .interactiveDismissDisabled(!finished)
            .confirmationDialog("Akhiri latihan?",isPresented:$exit,titleVisibility:.visible) {
                Button("Akhiri sesi",role:.destructive) { audio.stop();dismiss() }
                Button("Lanjutkan",role:.cancel) {}
            } message: { Text("XP yang sudah diperoleh tetap tersimpan.") }
    }
    func prompt(_ w: Word) -> some View {
        Glass {
            VStack(alignment:.leading,spacing:14) {
                Text(listening ? "Dengarkan audio" : typing ? "Ketik terjemahannya" : "Apa artinya?").font(.subheadline.weight(.semibold)).foregroundStyle(.secondary)
                HStack(spacing:12) {
                    Wowo(mood:listening ? "listen" : selected == nil ? "think":correct ? "happy":"sad",size:80)
                    if listening && selected == nil {
                        Text("Dengarkan, lalu pilih arti yang sesuai.").font(.title3.weight(.semibold))
                    } else {
                        VStack(alignment:.leading,spacing:6) {
                            Text(w.term).font(.system(.title2,design:.rounded,weight:.bold))
                            if let roman=w.roman { Text(roman).font(.footnote).foregroundStyle(.secondary) }
                        }
                    }
                    Spacer(minLength:0)
                }
                if VoicePlayer.available(w,lesson.language) {
                    HStack(spacing:10) {
                        FilledButton(title:audio.activeID==w.id ? "Putar ulang":"Dengarkan",icon:"speaker.wave.2.fill",primary:false) { audio.play(w,in:lesson.language) }
                        Button { audio.play(w,in:lesson.language,slow:true) } label: { Text("0,75×").font(.subheadline.bold()).padding(13).background(.thinMaterial,in:Capsule()) }.buttonStyle(PressScale())
                    }
                    Text(audio.error ? audio.status : w.audio?.label ?? "Suara sintetis perangkat").font(.caption2).foregroundStyle(audio.error ? .red:.secondary)
                }
                if !listening || selected != nil { Text(w.sourceLabel).font(.caption2).foregroundStyle(.secondary) }
            }.frame(maxWidth:.infinity,alignment:.leading)
        }
    }
    func choice(_ value: String,index: Int,word: Word) -> some View {
        let answered=selected != nil
        let isRight=answered && value==word.meaning
        let isWrong=answered && selected==value && !correct
        return Button { submit(value) } label: {
            HStack(spacing:12) {
                Text(String(UnicodeScalar(65+index)!)).font(.caption.bold()).frame(width:30,height:30).background(.thinMaterial,in:RoundedRectangle(cornerRadius:9))
                Text(value).font(.body.weight(.semibold)).multilineTextAlignment(.leading).frame(maxWidth:.infinity,alignment:.leading)
                if isRight { Image(systemName:"checkmark.circle.fill").foregroundStyle(.green) }
                if isWrong { Image(systemName:"xmark.circle.fill").foregroundStyle(.red) }
            }.padding(13).foregroundStyle(.primary)
            .background { RoundedRectangle(cornerRadius:17).fill(.regularMaterial) }
            .overlay { RoundedRectangle(cornerRadius:17).fill(isRight ? Color.green.opacity(0.18):isWrong ? Color.red.opacity(0.15):.clear) }
            .overlay(RoundedRectangle(cornerRadius:17).strokeBorder(isRight ? .green:isWrong ? .red:.white.opacity(0.2),lineWidth:isRight || isWrong ? 1.5:1))
        }.buttonStyle(PressScale()).disabled(answered || (listening && audio.playedID != word.id))
    }
    func feedback(_ word: Word) -> some View {
        Glass {
            VStack(alignment:.leading,spacing:12) {
                HStack(spacing:12) {
                    ZStack { Burst(good:correct); Wowo(mood:correct ? (combo>=3 ? "combo":"happy"):"sad",size:82) }.frame(width:90,height:86)
                    VStack(alignment:.leading,spacing:5) {
                        Text(correct ? (combo>=3 ? "Kombo \(combo)!":"Tepat sekali!"):"Belum tepat. Coba lagi!").font(.headline)
                        Text(correct ? "+\(store.data.expert ? 15:10) XP":"Masuk daftar pengulangan").font(.subheadline.weight(.semibold))
                            .foregroundStyle(correct ? .green:.red)
                        Text("\(word.term) = \(word.meaning)").font(.caption).foregroundStyle(.secondary)
                    }.frame(maxWidth:.infinity,alignment:.leading)
                }
                FilledButton(title:"Lanjut",icon:"arrow.right") { next() }
            }
        }.overlay(RoundedRectangle(cornerRadius:24).strokeBorder(correct ? .green.opacity(0.5):.red.opacity(0.5),lineWidth:1))
            .transition(reduced ? .identity:.move(edge:.bottom).combined(with:.opacity))
    }
    var result: some View {
        VStack(spacing:18) {
            Wowo(mood:"finish",size:165)
            Text("Latihan selesai!").font(.system(.largeTitle,design:.rounded,weight:.heavy))
            Text("\(score) dari \(lesson.words.count) jawaban benar").font(.headline).foregroundStyle(.secondary)
            Glass {
                HStack { StatTile(icon:"bolt.fill",value:"+\(earned)",title:"XP",tint:.orange); StatTile(icon:"checkmark.seal.fill",value:"\(score)",title:"Benar",tint:.green) }
            }
            FilledButton(title:"Kembali belajar",icon:"house.fill") { dismiss() }
        }.frame(maxWidth:.infinity).padding(.top,28)
    }
    func prepare() {
        audio.stop(); selected=nil; answerText=""; correct=false
        if !finished { options=current.options(expert:store.data.expert) }
    }
    func submit(_ value: String) {
        guard selected==nil, !finished, !listening || audio.playedID==current.id else { return }
        typingFocus=false; audio.stop()
        let ok=typing ? typedCorrect(current,value) : value==current.meaning
        if ok { score+=1; combo+=1; earned += store.data.expert ? 15:10 } else { combo=0 }
        store.data.answer(current,correct:ok)
        UINotificationFeedbackGenerator().notificationOccurred(ok ? .success:.error)
        withAnimation(reduced ? nil:.spring(response:0.43,dampingFraction:0.73)) { correct=ok;selected=value }
    }
    func next() {
        guard selected != nil else { return }
        index+=1
        if finished { store.data.sessions+=1;audio.stop() } else { prepare() }
    }
}
