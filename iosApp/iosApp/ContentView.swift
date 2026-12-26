import PhotosUI
import Shared
import SwiftUI
import UIKit

struct ComposeView: UIViewControllerRepresentable {
    let bridge: IosImageBridge
    let onPickImage: () -> Void
    let onTakePhoto: () -> Void
    let onRotateImage: () -> Void
    let onCropImage: (CropRect) -> Void
    let onShareResult: (String) -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(
            bridge: bridge,
            onPickImage: onPickImage,
            onTakePhoto: onTakePhoto,
            onRotateImage: onRotateImage,
            onCropImage: onCropImage,
            onShareResult: onShareResult,
            appVersion: Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0"
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    @State private var bridge = IosImageBridge()
    @State private var selectedPhoto: PhotosPickerItem?
    @State private var currentImage: UIImage?
    @State private var showPhotos = false
    @State private var showCamera = false
    @State private var showImageError = false
    @State private var imageError = ""
    @State private var shareText = ""
    @State private var showShare = false

    var body: some View {
        ComposeView(
            bridge: bridge,
            onPickImage: { showPhotos = true },
            onTakePhoto: {
                if UIImagePickerController.isSourceTypeAvailable(.camera) {
                    showCamera = true
                } else {
                    presentError("Camera không khả dụng trên thiết bị này. Hãy chọn ảnh từ thư viện.")
                }
            },
            onRotateImage: rotateCurrentImage,
            onCropImage: cropCurrentImage,
            onShareResult: { text in
                shareText = text
                showShare = true
            }
        )
        .photosPicker(isPresented: $showPhotos, selection: $selectedPhoto, matching: .images)
        .onChange(of: selectedPhoto) { _, item in
            guard let item else { return }
            Task {
                do {
                    guard let data = try await item.loadTransferable(type: Data.self),
                          data.count <= 40 * 1024 * 1024,
                          let image = UIImage(data: data) else {
                        presentError("Không thể mở ảnh đã chọn.")
                        return
                    }
                    useImage(image)
                } catch {
                    presentError("Không thể đọc ảnh này. Hãy thử ảnh khác.")
                }
            }
        }
        .sheet(isPresented: $showCamera) {
            CameraCapture { image in useImage(image) }
        }
        .sheet(isPresented: $showShare) {
            ShareResultSheet(text: shareText)
        }
        .alert("Ảnh không hợp lệ", isPresented: $showImageError) {
            Button("Đóng", role: .cancel) {}
        } message: {
            Text(imageError)
        }
    }

    private func useImage(_ image: UIImage) {
        let longestSide = max(image.size.width, image.size.height)
        guard longestSide > 0, image.size.width * image.size.height <= 100_000_000 else {
            presentError("Ảnh không có kích thước hợp lệ.")
            return
        }
        let scale = min(1.0, 1600.0 / longestSide)
        let size = CGSize(width: max(1, image.size.width * scale), height: max(1, image.size.height * scale))
        let normalized = imageRenderer(size: size).image { _ in
            image.draw(in: CGRect(origin: .zero, size: size))
        }
        guard let jpeg = normalized.jpegData(compressionQuality: 0.85), jpeg.count <= 10_000_000 else {
            presentError("Ảnh quá lớn để gửi tới máy chủ.")
            return
        }
        currentImage = normalized
        bridge.setImageData(data: jpeg as NSData, filename: "skin-image.jpg")
    }

    private func rotateCurrentImage() {
        guard let image = currentImage else { return }
        let size = CGSize(width: image.size.height, height: image.size.width)
        let rotated = imageRenderer(size: size).image { context in
            context.cgContext.translateBy(x: size.width / 2, y: size.height / 2)
            context.cgContext.rotate(by: .pi / 2)
            image.draw(in: CGRect(x: -image.size.width / 2, y: -image.size.height / 2,
                                  width: image.size.width, height: image.size.height))
        }
        useImage(rotated)
    }

    private func cropCurrentImage(_ rect: CropRect) {
        guard let image = currentImage else { return }
        let offset = CGPoint(x: CGFloat(rect.left) * image.size.width, y: CGFloat(rect.top) * image.size.height)
        let size = CGSize(width: max(1, CGFloat(rect.width) * image.size.width),
                          height: max(1, CGFloat(rect.height) * image.size.height))
        let cropped = imageRenderer(size: size).image { _ in
            image.draw(at: CGPoint(x: -offset.x, y: -offset.y))
        }
        useImage(cropped)
    }

    private func presentError(_ message: String) {
        imageError = message
        showImageError = true
    }

    private func imageRenderer(size: CGSize) -> UIGraphicsImageRenderer {
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        return UIGraphicsImageRenderer(size: size, format: format)
    }
}

struct ShareResultSheet: UIViewControllerRepresentable {
    let text: String

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: [text], applicationActivities: nil)
    }

    func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}

struct CameraCapture: UIViewControllerRepresentable {
    let onImage: (UIImage) -> Void
    @Environment(\.dismiss) private var dismiss

    func makeUIViewController(context: Context) -> UIImagePickerController {
        let picker = UIImagePickerController()
        picker.sourceType = .camera
        picker.delegate = context.coordinator
        return picker
    }

    func updateUIViewController(_ uiViewController: UIImagePickerController, context: Context) {}

    func makeCoordinator() -> Coordinator { Coordinator(parent: self) }

    final class Coordinator: NSObject, UINavigationControllerDelegate, UIImagePickerControllerDelegate {
        let parent: CameraCapture

        init(parent: CameraCapture) { self.parent = parent }

        func imagePickerController(_ picker: UIImagePickerController,
                                   didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]) {
            if let image = info[.originalImage] as? UIImage { parent.onImage(image) }
            parent.dismiss()
        }

        func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
            parent.dismiss()
        }
    }
}
