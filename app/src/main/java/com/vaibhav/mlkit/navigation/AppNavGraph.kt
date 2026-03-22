package com.vaibhav.mlkit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vaibhav.mlkit.features.barcode.BarcodeScannerScreen
import com.vaibhav.mlkit.features.facedetection.FaceDetectionScreen
import com.vaibhav.mlkit.features.facemesh.FaceMeshScreen
import com.vaibhav.mlkit.features.home.HomeScreen
import com.vaibhav.mlkit.features.imagelabeling.ImageLabelingScreen
import com.vaibhav.mlkit.features.languagedetection.LanguageDetectionScreen
import com.vaibhav.mlkit.features.objectdetection.ObjectDetectionScreen
import com.vaibhav.mlkit.features.posedetection.PoseDetectionScreen
import com.vaibhav.mlkit.features.smartreply.SmartReplyScreen
import com.vaibhav.mlkit.features.textrecognition.TextRecognitionScreen
import com.vaibhav.mlkit.features.translation.TranslationScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Home.route
    ) {
        composable(NavRoutes.Home.route) {
            HomeScreen(onFeatureClick = { route -> navController.navigate(route) })
        }
        composable(NavRoutes.TextRecognition.route) {
            TextRecognitionScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.LanguageDetection.route) {
            LanguageDetectionScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.Translation.route) {
            TranslationScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.SmartReply.route) {
            SmartReplyScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.BarcodeScanner.route) {
            BarcodeScannerScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.FaceDetection.route) {
            FaceDetectionScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.FaceMesh.route) {
            FaceMeshScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.PoseDetection.route) {
            PoseDetectionScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.ImageLabeling.route) {
            ImageLabelingScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoutes.ObjectDetection.route) {
            ObjectDetectionScreen(onBack = { navController.popBackStack() })
        }
    }
}

