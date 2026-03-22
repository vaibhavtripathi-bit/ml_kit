package com.vaibhav.mlkit.navigation

/**
 * Sealed hierarchy of all navigation routes.
 * Using object declarations avoids magic strings throughout the codebase.
 */
sealed class NavRoutes(val route: String) {
    data object Home : NavRoutes("home")
    data object TextRecognition : NavRoutes("text_recognition")
    data object LanguageDetection : NavRoutes("language_detection")
    data object Translation : NavRoutes("translation")
    data object SmartReply : NavRoutes("smart_reply")
    data object BarcodeScanner : NavRoutes("barcode_scanner")
    data object FaceDetection : NavRoutes("face_detection")
    data object FaceMesh : NavRoutes("face_mesh")
    data object PoseDetection : NavRoutes("pose_detection")
    data object ImageLabeling : NavRoutes("image_labeling")
    data object ObjectDetection : NavRoutes("object_detection")
}

