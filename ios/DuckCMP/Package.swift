// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "DuckCMP",
    platforms: [
        .iOS(.v15)
    ],
    products: [
        .library(
            name: "DuckCMP",
            targets: ["DuckCMP"]
        ),
    ],
    targets: [
        .target(
            name: "DuckCMP",
            path: "Sources/DuckCMP"
        ),
        .testTarget(
            name: "DuckCMPTests",
            dependencies: ["DuckCMP"],
            path: "Tests/DuckCMPTests"
        ),
    ]
)
