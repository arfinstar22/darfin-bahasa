import Foundation

struct AudioClip: Codable, Hashable {
    let kind: String?
    let file: String?
    let url: String?
    let speaker: String?
    let accent: String?
    let model: String?
    let license: String?
    let licenseUrl: String?
    let sourcePage: String?
    var label: String {
        kind == "generated" ? "Suara AI · \(model ?? "model bahasa")" : "Rekaman penutur · \(speaker ?? "Wikimedia Commons")"
    }
    var safeURL: URL? {
        if let file, file.range(of: #"^audio/neural/[A-Za-z0-9_-]+\.mp3$"#, options: .regularExpression) != nil {
            return URL(string: "https://darfin-bahasa.pages.dev/" + file)
        }
        if let url, let u = URL(string: url), u.scheme == "https", u.host == "upload.wikimedia.org", u.user == nil, u.port == nil { return u }
        return nil
    }
}
struct Word: Codable, Identifiable, Hashable {
    let id: String
    let term: String
    let meaning: String
    let roman: String?
    let category: String?
    let variety: String?
    let topic: Int?
    let source: String?
    let note: String?
    let audio: AudioClip?
    let typedEligible: Bool?
    let picks: [String]
    var topicName: String { category ?? (topic == 0 ? "Ungkapan dasar" : topic == 1 ? "Angka & waktu" : "Kalimat & kosakata") }
    var sourceLabel: String {
        switch source {
        case "abvd": return "ABVD · " + (variety ?? "catatan peneliti")
        case "asjp": return "ASJP · " + (variety ?? "notasi fonetik")
        case "nusax": return "NusaX · kalimat paralel"
        case "nusax-lex": return "NusaX · kosakata"
        default: return "Materi DarfinLingo"
        }
    }
    func options(expert: Bool) -> [String] {
        var seen: Set<String> = [meaning]
        let wrong = picks.shuffled().filter { seen.insert($0).inserted }
        return ([meaning] + Array(wrong.prefix(expert ? 5 : 3))).shuffled()
    }
}
struct Course: Codable, Identifiable, Hashable {
    let id: String
    let name: String
    let native: String
    let locale: String?
    let glyph: String
    let color: String
    let group: String
    let description: String
    let items: [Word]
    var varieties: [String] { Array(Set(items.compactMap(\.variety))).sorted() }
    func words(variety: String?) -> [Word] { items.filter { variety == nil || $0.variety == variety } }
}
struct LearningData: Codable, Equatable {
    var xp = 0
    var sessions = 0
    var current = "en"
    var expert = true
    var learned: Set<String> = []
    var missed: Set<String> = []
    var saved: Set<String> = []
    var review: [String: Date] = [:]
    var daily: [String: Int] = [:]
    var dayKey: String {
        let c = Calendar.current.dateComponents([.year,.month,.day], from: Date())
        return "\(c.year ?? 0)-\(c.month ?? 0)-\(c.day ?? 0)"
    }
    var todayXP: Int { daily[dayKey, default: 0] }
    mutating func answer(_ word: Word, correct: Bool) {
        review[word.id] = Date().addingTimeInterval(correct ? 86400 : 0)
        if correct {
            xp += expert ? 15 : 10
            daily[dayKey, default: 0] += expert ? 15 : 10
            learned.insert(word.id); missed.remove(word.id)
        } else { missed.insert(word.id) }
    }
    mutating func toggleSaved(_ word: Word) {
        if saved.contains(word.id) { saved.remove(word.id) } else { saved.insert(word.id) }
    }
    func due(_ word: Word) -> Bool { review[word.id].map { $0 <= Date() } ?? false }
}
enum PracticeMode: String, CaseIterable, Identifiable {
    case quiz = "Kuis kosakata", listening = "Listening", typing = "Ketik terjemahan", review = "Ulangi kesalahan", revision = "Kartu ulang"
    var id: String { rawValue }
    var icon: String {
        switch self { case .quiz: return "bolt.fill"; case .listening: return "headphones"; case .typing: return "keyboard"; case .review: return "arrow.counterclockwise"; case .revision: return "rectangle.on.rectangle" }
    }
}
struct Lesson: Identifiable {
    let id = UUID()
    let mode: PracticeMode
    let language: Course
    let words: [Word]
}
func normalized(_ value: String) -> String {
    value.folding(options: [.caseInsensitive, .diacriticInsensitive], locale: Locale(identifier:"id_ID"))
        .components(separatedBy: CharacterSet.alphanumerics.inverted).filter { !$0.isEmpty }.joined(separator: " ")
}
func typedCorrect(_ word: Word, _ input: String) -> Bool {
    let value = normalized(input)
    if value.isEmpty { return false }
    return word.meaning.replacingOccurrences(of: " atau ", with: "/")
        .components(separatedBy: "/").contains { normalized($0) == value }
}
enum Catalog {
    static func load(url: URL) throws -> [Course] { try JSONDecoder().decode([Course].self, from: Data(contentsOf: url)) }
}
