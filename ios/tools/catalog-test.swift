import Foundation
@main struct Test {
    static func main() throws {
        let courses=try Catalog.load(url:URL(fileURLWithPath:CommandLine.arguments[1]))
        precondition(courses.count==31)
        precondition(courses.reduce(0){$0+$1.items.count} >= 10000)
        precondition(courses.contains{$0.id=="wakatobi" && $0.items.count>=300})
        for c in courses {
            precondition(Set(c.items.map(\.id)).count==c.items.count)
            for w in c.items {
                let choices=w.options(expert:true)
                precondition(choices.contains(w.meaning) && Set(choices).count==choices.count)
                if let a=w.audio { precondition(a.safeURL != nil) }
            }
        }
        let w=courses[0].items[0]
        var data=LearningData();data.answer(w,correct:true);data.toggleSaved(w)
        precondition(data.xp==15 && data.learned.contains(w.id) && data.saved.contains(w.id))
        let recovered=try JSONDecoder().decode(LearningData.self,from:JSONEncoder().encode(data))
        precondition(recovered==data)
        precondition(typedCorrect(w,w.meaning))
        print("PASS: \(courses.count) languages, \(courses.reduce(0){$0+$1.items.count}) entries, quiz/typing/progress/audio contracts.")
    }
}
