import SwiftUI
import UIKit

extension Color {
    static let jungle = Color(red:0.05, green:0.38, blue:0.29)
    static let lime = Color(red:0.80, green:0.94, blue:0.52)
    static let mintGlow = Color(red:0.29, green:0.77, blue:0.52)
    init(hex: String) {
        let n = UInt64(hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted), radix: 16) ?? 0xCDEEE5
        self.init(red: Double((n >> 16) & 255)/255, green: Double((n >> 8) & 255)/255, blue: Double(n & 255)/255)
    }
}
struct AmbientBackground: View {
    @Environment(\.colorScheme) var mode
    var body: some View {
        ZStack {
            Color(uiColor: .systemGroupedBackground)
            Circle().fill(Color.mintGlow.opacity(mode == .dark ? 0.16 : 0.26)).frame(width:430).blur(radius:100).offset(x: -150,y:-290)
            Circle().fill(Color.lime.opacity(mode == .dark ? 0.09 : 0.32)).frame(width:330).blur(radius:90).offset(x:150,y:-190)
            Circle().fill(.teal.opacity(0.12)).frame(width:300).blur(radius:90).offset(x:140,y:330)
        }.ignoresSafeArea().accessibilityHidden(true)
    }
}
struct Glass<Content: View>: View {
    var radius: CGFloat = 24
    @ViewBuilder var content: Content
    var body: some View {
        content.padding(16)
            .background(.regularMaterial, in: RoundedRectangle(cornerRadius:radius))
            .overlay(RoundedRectangle(cornerRadius:radius).strokeBorder(.white.opacity(0.22), lineWidth:1))
            .shadow(color:.black.opacity(0.055),radius:15,x:0,y:6)
    }
}
struct PressScale: ButtonStyle {
    @Environment(\.accessibilityReduceMotion) var reduced
    func makeBody(configuration: Configuration) -> some View {
        configuration.label.scaleEffect(configuration.isPressed && !reduced ? 0.97 : 1)
            .animation(reduced ? nil : .spring(response:0.28,dampingFraction:0.72), value:configuration.isPressed)
    }
}
struct FilledButton: View {
    let title: String; let icon: String; var primary = true; let action: () -> Void
    var body: some View {
        Button(action:action) {
            Label(title,systemImage:icon).font(.headline).frame(maxWidth:.infinity,minHeight:48)
                .foregroundStyle(primary ? .white : Color.primary)
                .background { if primary { RoundedRectangle(cornerRadius:16).fill(Color.jungle) } else { RoundedRectangle(cornerRadius:16).fill(.thinMaterial) } }
                .overlay(RoundedRectangle(cornerRadius:16).strokeBorder(.white.opacity(0.18),lineWidth:1))
        }.buttonStyle(PressScale())
    }
}
struct Wowo: View {
    let mood: String
    var size: CGFloat = 112
    @Environment(\.accessibilityReduceMotion) var reduced
    @State private var up = false
    var body: some View {
        Image(mood == "idle" ? "wowo" : "wowo_"+mood)
            .resizable().scaledToFit().frame(width:size,height:size)
            .scaleEffect(!reduced && up ? (mood=="sad" ? 0.95:1.045):1)
            .rotationEffect(.degrees(!reduced && up && mood=="sad" ? -4:0))
            .offset(y: !reduced && up ? (mood=="happy" || mood=="combo" ? -7:-3):0)
            .onAppear { if !reduced { withAnimation(.easeInOut(duration:1.65).repeatForever(autoreverses:true)) { up=true } } }
            .accessibilityLabel("Wowo")
    }
}
struct Burst: View {
    let good: Bool
    @Environment(\.accessibilityReduceMotion) var reduced
    @State var expanded = false
    var body: some View {
        ZStack {
            ForEach(0..<10) { i in
                let angle = Double(i)*Double.pi/5
                Image(systemName: i % 3 == 0 ? "sparkle":"circle.fill")
                    .font(.system(size:i % 3 == 0 ? 12:5,weight:.bold))
                    .foregroundStyle(good ? (i % 2 == 0 ? Color.mintGlow:Color.orange):Color.red.opacity(0.45))
                    .offset(x:expanded ? CGFloat(cos(angle))*52:0,y:expanded ? CGFloat(sin(angle))*38:0)
                    .opacity(expanded ? 0:0.9)
            }
        }.onAppear { if !reduced { withAnimation(.easeOut(duration:0.8)) { expanded=true } } }
        .opacity(reduced ? 0:1).allowsHitTesting(false).accessibilityHidden(true)
    }
}
struct StatTile: View {
    let icon: String; let value: String; let title: String; let tint: Color
    var body: some View {
        Glass(radius:20) {
            VStack(alignment:.leading,spacing:7) {
                Image(systemName:icon).font(.system(size:18,weight:.semibold)).foregroundStyle(tint)
                Text(value).font(.system(.title2,design:.rounded,weight:.bold)).contentTransition(.numericText())
                Text(title).font(.caption).foregroundStyle(.secondary)
            }.frame(maxWidth:.infinity,alignment:.leading)
        }
    }
}
struct LanguageBadge: View {
    let course: Course
    var body: some View {
        Text(course.glyph).font(.system(.headline,design:.rounded,weight:.bold)).foregroundStyle(Color.jungle)
            .frame(width:48,height:48).background(Color(hex:course.color),in:RoundedRectangle(cornerRadius:15))
    }
}
struct SearchField: View {
    @Binding var text: String
    let placeholder: String
    var body: some View {
        HStack {
            Image(systemName:"magnifyingglass").foregroundStyle(.secondary)
            TextField(placeholder,text:$text).textInputAutocapitalization(.never).autocorrectionDisabled()
            if !text.isEmpty { Button { text="" } label: { Image(systemName:"xmark.circle.fill").foregroundStyle(.secondary) }.accessibilityLabel("Hapus pencarian") }
        }.padding(14).background(.regularMaterial,in:RoundedRectangle(cornerRadius:16))
    }
}
