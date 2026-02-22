import SwiftUI

public struct ConsentDialogView: View {
    let config: ConsentConfig
    let onComplete: () -> Void

    @State private var toggleStates: [Int: Bool] = [:]
    @State private var showDetails: Bool

    public init(config: ConsentConfig? = nil, onComplete: @escaping () -> Void = {}) {
        self.config = config ?? DuckCMP.getConfig()
        self.onComplete = onComplete
        let isBanner = self.config.layout == .banner
        self._showDetails = State(initialValue: isBanner ? false : self.config.showCategoryToggles)
        var initial: [Int: Bool] = [:]
        let savedResult = DuckCMP.getConsentResult()
        for cat in self.config.categories {
            if cat.isRequired {
                initial[cat.id] = true
            } else if let result = savedResult {
                initial[cat.id] = result.hasConsent(categoryId: cat.id)
            } else {
                initial[cat.id] = false
            }
        }
        self._toggleStates = State(initialValue: initial)
    }

    public var body: some View {
        ZStack {
            config.theme.overlayColor
                .ignoresSafeArea()
                .onTapGesture {
                    guard !config.requireConsent else { return }
                    DuckCMP.notifyDialogDismissed()
                    onComplete()
                }

            switch config.layout {
            case .popup:
                popupContent
            case .banner:
                bannerContent
            case .bottomSheet:
                bottomSheetContent
            case .fullscreen:
                fullscreenContent
            }
        }
    }

    // MARK: - POPUP

    private var popupContent: some View {
        VStack(alignment: .leading, spacing: 12) {
            dialogHeader

            if showDetails {
                categoryList(maxHeight: 300)
            }

            buttonsColumn
        }
        .padding(24)
        .background(config.theme.backgroundColor)
        .cornerRadius(config.theme.cornerRadius)
        .padding(24)
    }

    // MARK: - BANNER

    private var bannerContent: some View {
        VStack {
            Spacer()

            VStack(alignment: .leading, spacing: 8) {
                dragHandle

                Text(config.dialogTitle)
                    .font(.headline.bold())
                    .foregroundColor(config.theme.titleColor)

                Text(config.dialogMessage)
                    .font(.caption)
                    .foregroundColor(config.theme.textColor)
                    .lineSpacing(2)
                    .lineLimit(showDetails ? nil : 2)

                if showDetails {
                    categoryList(maxHeight: 200)
                }

                bannerButtons
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
            .background(config.theme.backgroundColor)
            .cornerRadius(config.theme.cornerRadius, corners: [.topLeft, .topRight])
        }
    }

    // MARK: - BOTTOM SHEET

    private var bottomSheetContent: some View {
        VStack {
            Spacer()
                .frame(maxHeight: UIScreen.main.bounds.height * 0.15)

            VStack(alignment: .leading, spacing: 12) {
                dragHandle
                dialogHeader

                ScrollView {
                    VStack(spacing: 0) {
                        if showDetails {
                            ForEach(config.categories) { category in
                                categoryRow(category)
                                if category.id != config.categories.last?.id {
                                    Divider().padding(.vertical, 2)
                                }
                            }
                        }
                    }
                }

                buttonsColumn
            }
            .padding(24)
            .background(config.theme.backgroundColor)
            .cornerRadius(config.theme.cornerRadius, corners: [.topLeft, .topRight])
        }
    }

    // MARK: - FULLSCREEN

    private var fullscreenContent: some View {
        VStack(alignment: .leading, spacing: 12) {
            dialogHeader

            ScrollView {
                VStack(spacing: 0) {
                    if showDetails {
                        ForEach(config.categories) { category in
                            categoryRow(category)
                            if category.id != config.categories.last?.id {
                                Divider().padding(.vertical, 2)
                            }
                        }
                    }
                }
            }

            buttonsColumn
        }
        .padding(24)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .background(config.theme.backgroundColor)
        .ignoresSafeArea()
    }

    // MARK: - Dynamic Buttons (respects config.buttons order)

    private var buttonsColumn: some View {
        VStack(spacing: 8) {
            ForEach(config.buttons, id: \.self) { button in
                switch button {
                case .acceptAll:
                    acceptAllButton
                case .rejectAll:
                    rejectAllButton
                case .saveChoices:
                    if showDetails {
                        saveChoicesButton
                    }
                case .manage:
                    if !showDetails {
                        manageButton
                    }
                }
            }
        }
    }

    /// Banner: accept/reject side-by-side, save/manage stacked
    private var bannerButtons: some View {
        VStack(spacing: 8) {
            // Save choices (when expanded and in list)
            if showDetails && config.buttons.contains(.saveChoices) {
                saveChoicesButton
            }

            // Accept + Reject side-by-side when both present
            let hasAccept = config.buttons.contains(.acceptAll)
            let hasReject = config.buttons.contains(.rejectAll)

            if hasAccept && hasReject {
                let acceptFirst = (config.buttons.firstIndex(of: .acceptAll) ?? 0) < (config.buttons.firstIndex(of: .rejectAll) ?? 0)

                HStack(spacing: 8) {
                    if acceptFirst {
                        acceptAllButton
                        rejectAllButton
                    } else {
                        rejectAllButton
                        acceptAllButton
                    }
                }
            } else {
                if hasAccept { acceptAllButton }
                if hasReject { rejectAllButton }
            }

            // Manage link
            if !showDetails && config.buttons.contains(.manage) {
                manageButton
            }
        }
    }

    // MARK: - Button Views

    private var acceptAllButton: some View {
        Button(action: acceptAll) {
            Text(config.acceptAllLabel)
                .fontWeight(.semibold)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
        }
        .foregroundColor(config.theme.buttonTextColor)
        .background(config.theme.primaryColor)
        .cornerRadius(config.theme.cornerRadius)
    }

    private var rejectAllButton: some View {
        Button(action: rejectAll) {
            Text(config.rejectAllLabel)
                .fontWeight(.semibold)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
        }
        .foregroundColor(config.theme.secondaryButtonTextColor)
        .overlay(
            RoundedRectangle(cornerRadius: config.theme.cornerRadius)
                .stroke(config.theme.secondaryButtonTextColor, lineWidth: 1)
        )
    }

    private var saveChoicesButton: some View {
        Button(action: saveChoices) {
            Text(config.saveChoicesLabel)
                .fontWeight(.semibold)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
        }
        .foregroundColor(config.theme.buttonTextColor)
        .background(config.theme.primaryColor)
        .cornerRadius(config.theme.cornerRadius)
    }

    private var manageButton: some View {
        Button(action: { showDetails = true }) {
            Text(config.manageLabel)
                .foregroundColor(config.theme.secondaryButtonTextColor)
                .frame(maxWidth: .infinity)
        }
    }

    // MARK: - Shared Components

    private var dialogHeader: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(config.dialogTitle)
                .font(.title2.bold())
                .foregroundColor(config.theme.titleColor)

            Text(config.dialogMessage)
                .font(.subheadline)
                .foregroundColor(config.theme.textColor)
                .lineSpacing(4)
        }
    }

    private var dragHandle: some View {
        RoundedRectangle(cornerRadius: 2)
            .fill(config.theme.textColor.opacity(0.2))
            .frame(width: 40, height: 4)
            .frame(maxWidth: .infinity)
            .padding(.bottom, 4)
    }

    private func categoryList(maxHeight: CGFloat) -> some View {
        ScrollView {
            VStack(spacing: 0) {
                ForEach(config.categories) { category in
                    categoryRow(category)
                    if category.id != config.categories.last?.id {
                        Divider().padding(.vertical, 4)
                    }
                }
            }
        }
        .frame(maxHeight: maxHeight)
    }

    private func categoryRow(_ category: ConsentCategory) -> some View {
        HStack(alignment: .center) {
            VStack(alignment: .leading, spacing: 4) {
                Text(category.name)
                    .font(.subheadline.weight(.medium))
                    .foregroundColor(config.theme.titleColor)

                Text(category.description)
                    .font(.caption)
                    .foregroundColor(config.theme.textColor.opacity(0.7))
                    .lineSpacing(2)

                if category.isRequired {
                    Text("Always active")
                        .font(.caption2.weight(.medium))
                        .foregroundColor(config.theme.primaryColor)
                }
            }

            Spacer()

            Toggle("", isOn: Binding(
                get: { toggleStates[category.id] ?? category.isRequired },
                set: { newValue in
                    if !category.isRequired {
                        toggleStates[category.id] = newValue
                    }
                }
            ))
            .labelsHidden()
            .disabled(category.isRequired)
            .tint(config.theme.primaryColor)
        }
        .padding(.vertical, 8)
    }

    // MARK: - Actions

    private func acceptAll() {
        DuckCMP.saveConsent(result: ConsentResult.acceptAll(categories: config.categories))
        onComplete()
    }

    private func rejectAll() {
        DuckCMP.saveConsent(result: ConsentResult.rejectAll(categories: config.categories))
        onComplete()
    }

    private func saveChoices() {
        DuckCMP.saveConsent(result: ConsentResult.partial(categories: config.categories, consents: toggleStates))
        onComplete()
    }
}

// MARK: - Corner Radius Helper

extension View {
    func cornerRadius(_ radius: CGFloat, corners: UIRectCorner) -> some View {
        clipShape(RoundedCornerShape(radius: radius, corners: corners))
    }
}

struct RoundedCornerShape: Shape {
    var radius: CGFloat
    var corners: UIRectCorner

    func path(in rect: CGRect) -> Path {
        let path = UIBezierPath(
            roundedRect: rect,
            byRoundingCorners: corners,
            cornerRadii: CGSize(width: radius, height: radius)
        )
        return Path(path.cgPath)
    }
}
