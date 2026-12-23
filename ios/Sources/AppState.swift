import SwiftUI
import AVFoundation
import UIKit

@MainActor final class StudyStore: ObservableObject {
    @Published var data: LearningData { didSet { persist() } }
    @Published private(set) var courses: [Course] = []
    @Published private(set) var loadError = false
    @Published var variety: String?
    private let key = "darfinlingo.ios.progress.v1"
    init() {
        if let bytes = UserDefaults.standard.data(forKey: key), let existing = try? JSONDecoder().decode(LearningData.self, from: bytes) { data = existing }
        else { data = LearningData() }
        reload()
    }
    func reload() {
        do {
            guard let url = Bundle.main.url(forResource: "lessons", withExtension: "json") else { throw CocoaError(.fileNoSuchFile) }
            courses = try Catalog.load(url: url); loadError = courses.isEmpty
            if !courses.contains(where: { $0.id == data.current }) { data.current = courses.first?.id ?? "en" }
        } catch { loadError = true }
    }
    var course: Course? { courses.first { $0.id == data.current } ?? courses.first }
    var words: [Word] { course?.words(variety: variety) ?? [] }
    var count: Int { courses.reduce(0) { $0 + $1.items.count } }
    var learnedCount: Int { words.filter { data.learned.contains($0.id) }.count }
    func choose(_ course: Course) { variety = nil; data.current = course.id }
    func persist() { if let encoded = try? JSONEncoder().encode(data) { UserDefaults.standard.set(encoded, forKey: key) } }
}
@MainActor final class VoicePlayer: NSObject, ObservableObject, AVAudioPlayerDelegate, AVSpeechSynthesizerDelegate {
    @Published var activeID: String?
    @Published var playedID: String?
    @Published var status = ""
    @Published var error = false
    private var player: AVAudioPlayer?
    private let speech = AVSpeechSynthesizer()
    private var task: Task<Void, Never>?
    private var token = UUID()
    override init() { super.init(); speech.delegate = self }
    static func voice(_ course: Course) -> AVSpeechSynthesisVoice? {
        guard course.group == "Dunia", let locale = course.locale else { return nil }
        let lang = locale.lowercased()
        return AVSpeechSynthesisVoice.speechVoices().filter { v in
            let t = v.language.lowercased()
            return lang.contains("-") ? t == lang : t.split(separator:"-").first.map(String.init) == lang
        }.sorted { $0.quality.rawValue > $1.quality.rawValue }.first
    }
    static func available(_ word: Word, _ course: Course) -> Bool { word.audio?.safeURL != nil || voice(course) != nil }
    func stop(reset: Bool = true) {
        token = UUID(); task?.cancel(); task = nil
        player?.stop(); player = nil; speech.stopSpeaking(at: .immediate)
        activeID = nil; if reset { playedID = nil }; status = ""; error = false
    }
    func play(_ word: Word, in course: Course, slow: Bool = false) {
        stop(); let request = token
        activeID = word.id; status = "Menyiapkan audio…"
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .spokenAudio)
        try? AVAudioSession.sharedInstance().setActive(true)
        if let clip = word.audio, let url = clip.safeURL {
            task = Task { [weak self] in
                do {
                    let (bytes, response) = try await URLSession.shared.data(from: url)
                    guard !Task.isCancelled, let self, self.token == request else { return }
                    guard let http = response as? HTTPURLResponse, (200..<300).contains(http.statusCode), bytes.count < 24_000_000 else { throw URLError(.badServerResponse) }
                    let p = try AVAudioPlayer(data: bytes)
                    p.enableRate = true; p.rate = slow ? 0.75 : 1; p.delegate = self
                    self.player = p
                    guard p.play() else { throw URLError(.cannotDecodeContentData) }
                    self.playedID = word.id; self.status = clip.label
                } catch {
                    guard let self, self.token == request else { return }
                    self.activeID = nil; self.status = "Audio tidak dapat diputar. Periksa internet."; self.error = true
                }
            }
        } else if let voice = Self.voice(course) {
            let utterance = AVSpeechUtterance(string: word.term)
            utterance.voice = voice; utterance.rate = AVSpeechUtteranceDefaultSpeechRate * (slow ? 0.72 : 0.93)
            speech.speak(utterance); status = "Suara sintetis perangkat"
        } else { activeID = nil; status = "Audio bahasa ini belum tersedia."; error = true }
    }
    nonisolated func audioPlayerDidFinishPlaying(_ player: AVAudioPlayer, successfully flag: Bool) {
        Task { @MainActor [weak self] in
            guard let self, self.player === player else { return }
            self.activeID = nil
            if !flag { self.status = "Audio gagal diputar."; self.error = true }
        }
    }
    nonisolated func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didStart utterance: AVSpeechUtterance) {
        Task { @MainActor [weak self] in guard let self, self.speech.isSpeaking else { return }; self.playedID = self.activeID }
    }
    nonisolated func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didFinish utterance: AVSpeechUtterance) {
        Task { @MainActor [weak self] in guard let self, !self.speech.isSpeaking else { return }; self.activeID = nil }
    }
}
