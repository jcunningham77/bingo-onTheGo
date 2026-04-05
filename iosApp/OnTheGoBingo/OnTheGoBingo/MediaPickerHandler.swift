//
//  MediaPickerHandler.swift
//  OnTheGoBingo
//

import UIKit
import PhotosUI
import ComposeApp

class MediaPickerHandler: NSObject {

    static let shared = MediaPickerHandler()

    private var currentPicker: MediaPicker? = nil

    /// Register the Kotlin-side handler so rememberMediaPicker can call through to Swift.
    func setup() {
        IosMediaPickerKt.registerIosMediaPickerHandler { [weak self] picker, source in
            self?.currentPicker = picker
            self?.presentPicker(source: source)
        }
    }

    // MARK: - Private

    private func presentPicker(source: MediaSource) {
        guard let rootVC = topViewController() else {
            currentPicker?.deliverResult(bytes: nil)
            currentPicker = nil
            return
        }

        if source.name == "CAMERA" {
            guard UIImagePickerController.isSourceTypeAvailable(.camera) else {
                currentPicker?.deliverResult(bytes: nil)
                currentPicker = nil
                return
            }
            let picker = UIImagePickerController()
            picker.sourceType = .camera
            picker.delegate = self
            rootVC.present(picker, animated: true)
        } else {
            var config = PHPickerConfiguration()
            config.filter = .images
            config.selectionLimit = 1
            let picker = PHPickerViewController(configuration: config)
            picker.delegate = self
            rootVC.present(picker, animated: true)
        }
    }

    private func topViewController() -> UIViewController? {
        guard
            let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
            let window = windowScene.windows.first(where: { $0.isKeyWindow })
        else { return nil }

        var top = window.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }

    private func deliverImage(_ image: UIImage?) {
        guard
            let image = image,
            let jpegData = image.jpegData(compressionQuality: 0.85)
        else {
            currentPicker?.deliverResult(bytes: nil)
            currentPicker = nil
            return
        }
        currentPicker?.deliverResult(bytes: jpegData.toKotlinByteArray())
        currentPicker = nil
    }
}

// MARK: - UIImagePickerControllerDelegate (camera)

extension MediaPickerHandler: UIImagePickerControllerDelegate, UINavigationControllerDelegate {
    func imagePickerController(
        _ picker: UIImagePickerController,
        didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]
    ) {
        picker.dismiss(animated: true)
        let image = info[.editedImage] as? UIImage ?? info[.originalImage] as? UIImage
        deliverImage(image)
    }

    func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
        picker.dismiss(animated: true)
        currentPicker?.deliverResult(bytes: nil)
        currentPicker = nil
    }
}

// MARK: - PHPickerViewControllerDelegate (gallery)

extension MediaPickerHandler: PHPickerViewControllerDelegate {
    func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
        picker.dismiss(animated: true)

        guard let result = results.first else {
            currentPicker?.deliverResult(bytes: nil)
            currentPicker = nil
            return
        }

        result.itemProvider.loadObject(ofClass: UIImage.self) { [weak self] object, _ in
            DispatchQueue.main.async {
                self?.deliverImage(object as? UIImage)
            }
        }
    }
}

// MARK: - Data helper

private extension Data {
    func toKotlinByteArray() -> KotlinByteArray {
        let array = KotlinByteArray(size: Int32(count))
        let bytes = [UInt8](self)
        for (i, byte) in bytes.enumerated() {
            array.set(index: Int32(i), value: Int8(bitPattern: byte))
        }
        return array
    }
}
