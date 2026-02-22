import SwiftUI

public struct ConsentTheme {
    public let primaryColor: Color
    public let backgroundColor: Color
    public let textColor: Color
    public let titleColor: Color
    public let buttonTextColor: Color
    public let secondaryButtonTextColor: Color
    public let cornerRadius: CGFloat
    public let overlayColor: Color

    public init(
        primaryColor: Color = Color(red: 0.098, green: 0.463, blue: 0.824),
        backgroundColor: Color = .white,
        textColor: Color = Color(white: 0.129),
        titleColor: Color = Color(white: 0.129),
        buttonTextColor: Color = .white,
        secondaryButtonTextColor: Color = Color(red: 0.098, green: 0.463, blue: 0.824),
        cornerRadius: CGFloat = 12,
        overlayColor: Color = Color.black.opacity(0.5)
    ) {
        self.primaryColor = primaryColor
        self.backgroundColor = backgroundColor
        self.textColor = textColor
        self.titleColor = titleColor
        self.buttonTextColor = buttonTextColor
        self.secondaryButtonTextColor = secondaryButtonTextColor
        self.cornerRadius = cornerRadius
        self.overlayColor = overlayColor
    }
}
