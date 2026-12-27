package `in`.krishibondhu.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Image
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import org.json.JSONArray
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

// Public color: AiCropDoctor.kt can also access Leaf
val Leaf = Color(0xFF176B3A)
private val Pale = Color(0xFFEAF5EC)
private val Ink = Color(0xFF173326)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        TranslationCache.load(this)
        setContent {
            KrishiBondhuApp()
        }
    }
}

data class UserForm(
    val name: String,
    val role: String,
    val phone: String,
    val email: String,
    val village: String,
    val district: String,
    val state: String
)

data class Listing(
    val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val role: String = "farmer",
    val crop: String = "",
    val variety: String = "",
    val quantity: Double = 0.0,
    val unit: String = "kg",
    val price: Double = 0.0,
    val quality: String = "",
    val harvestDate: String = "",
    val village: String = "",
    val district: String = "",
    val state: String = "",
    val phone: String = "",
    val description: String = "",
    val photoUrls: List<String> = emptyList(),
    val photoPublicIds: List<String> = emptyList(),
    val status: String = "available",
    val createdAt: Long = System.currentTimeMillis(),
    val pinCode: String = "",
    val postOffice: String = "",
    val policeStation: String = "",
    val block: String = "",
    val subDistrict: String = ""
)

data class ListingDraft(
    val crop: String,
    val variety: String,
    val quantity: Double,
    val unit: String,
    val price: Double,
    val quality: String,
    val harvestDate: String,
    val village: String,
    val district: String,
    val state: String,
    val phone: String,
    val description: String,
    val pinCode: String = "",
    val postOffice: String = "",
    val policeStation: String = "",
    val block: String = "",
    val subDistrict: String = ""
)

data class CloudinaryUploadResult(
    val secureUrl: String,
    val publicId: String
)

// CLOUDINARY IMAGE UPLOAD

private suspend fun uploadToCloudinary(
    bytes: ByteArray,
    fileName: String,
    mimeType: String
): CloudinaryUploadResult = withContext(Dispatchers.IO) {

    require(bytes.isNotEmpty()) {
        "Selected image is empty."
    }

    require(bytes.size <= 10 * 1024 * 1024) {
        "Image must be 10 MB or smaller."
    }

    val cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME
    val uploadPreset = BuildConfig.CLOUDINARY_UPLOAD_PRESET

    require(cloudName.isNotBlank() && uploadPreset.isNotBlank()) {
        "Cloudinary is not configured."
    }

    val boundary = "----KrishiBondhu${UUID.randomUUID()}"

    val connection = URL(
        "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
    ).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 30000
        connection.readTimeout = 60000

        connection.setRequestProperty(
            "Content-Type",
            "multipart/form-data; boundary=$boundary"
        )

        DataOutputStream(connection.outputStream).use { out ->

            fun field(name: String, value: String) {
                out.writeBytes("--$boundary\r\n")
                out.writeBytes(
                    "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                )
                out.write(value.toByteArray(Charsets.UTF_8))
                out.writeBytes("\r\n")
            }

            out.writeBytes("--$boundary\r\n")
            out.writeBytes(
                "Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"\r\n"
            )
            out.writeBytes("Content-Type: $mimeType\r\n\r\n")
            out.write(bytes)
            out.writeBytes("\r\n")

            field("upload_preset", uploadPreset)

            out.writeBytes("--$boundary--\r\n")
            out.flush()
        }

        val status = connection.responseCode

        val stream = if (status in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val body = stream?.bufferedReader()?.use {
            it.readText()
        }.orEmpty()

        val json = JSONObject(body)

        if (status !in 200..299) {
            error(
                json.optJSONObject("error")
                    ?.optString("message")
                    ?: "Cloudinary upload failed (HTTP $status)."
            )
        }

        CloudinaryUploadResult(
            secureUrl = json.getString("secure_url"),
            publicId = json.getString("public_id")
        )

    } finally {
        connection.disconnect()
    }
}


// DELETE_LISTING_BACKEND_API

private suspend fun deleteListingFromBackend(listingId: String) =
    withContext(Dispatchers.IO) {

        val baseUrl = BuildConfig.AI_API_BASE_URL.trim().trimEnd('/')

        require(baseUrl.isNotBlank()) {
            "Backend URL is not configured. Listing was not deleted."
        }

        val user = FirebaseAuth.getInstance().currentUser
            ?: error("Please sign in again.")

        val token = user.getIdToken(true).await().token
            ?: error("Could not get Firebase authentication token.")

        val connection = URL(
            "$baseUrl/api/listings/$listingId"
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 20000
            connection.readTimeout = 45000

            connection.setRequestProperty(
                "Authorization",
                "Bearer $token"
            )

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseBody = stream?.bufferedReader()?.use {
                it.readText()
            }.orEmpty()

            val json = if (responseBody.isNotBlank()) {
                JSONObject(responseBody)
            } else {
                JSONObject()
            }

            if (status !in 200..299 || !json.optBoolean("ok", false)) {
                error(
                    json.optString(
                        "error",
                        "Listing deletion failed (HTTP $status)."
                    )
                )
            }

            json

        } finally {
            connection.disconnect()
        }
    }

// MAIN APP

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KrishiBondhuApp() {

    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            "krishibondhu_preferences",
            Context.MODE_PRIVATE
        )
    }

    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()

    var languageCode by remember {
        mutableStateOf(prefs.getString("language_code", "").orEmpty())
    }

    var user by remember { mutableStateOf(auth.currentUser) }
    var role by remember { mutableStateOf("farmer") }
    var userName by remember { mutableStateOf("") }

    var userProfile by remember {
        mutableStateOf(
            mapOf(
                "village" to "",
                "district" to "",
                "state" to "West Bengal",
                "phone" to ""
            )
        )
    }

    var showSplash by remember { mutableStateOf(true) }
    var showLanguageSelection by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf("home") }
    var forgotEmail by remember { mutableStateOf("") }

    val activity = context as? Activity

    LaunchedEffect(showSplash) {
        if (showSplash) {
            kotlinx.coroutines.delay(2500)
            showSplash = false
        }
    }

    DisposableEffect(showSplash) {
        val decor = activity?.window?.decorView
        val oldFlags = decor?.systemUiVisibility ?: 0

        if (showSplash) {
            decor?.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }

        onDispose {
            decor?.systemUiVisibility = oldFlags
        }
    }
    var listings by remember { mutableStateOf(emptyList<Listing>()) }
    var editing by remember { mutableStateOf<Listing?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val t: (String) -> String = { key ->
        uiText(languageCode.ifBlank { "en" }, key)
    }

    LaunchedEffect(languageCode) {
        if (languageCode.isNotBlank()) {
            runCatching {
                syncTranslationPack(context, languageCode)
            }
        }
    }

    // LOAD USER PROFILE

    LaunchedEffect(user?.uid) {
        val current = user

        if (current != null) {
            try {
                val profile = db.collection("users")
                    .document(current.uid)
                    .get()
                    .await()

                role = profile.getString("role") ?: role

                userName = profile.getString("name")
                    ?: current.displayName
                            ?: current.email.orEmpty()

                userProfile = mapOf(
                    "village" to profile.getString("village").orEmpty(),
                    "district" to profile.getString("district").orEmpty(),
                    "state" to (profile.getString("state") ?: "West Bengal"),
                    "phone" to profile.getString("phone").orEmpty()
                )

            } catch (_: Exception) {
                // Profile loading failure
            }
        }
    }

    // FIRESTORE LISTENER

    DisposableEffect(user?.uid) {

        var registration: ListenerRegistration? = null

        if (user != null) {

            registration = db.collection("listings")
                .addSnapshotListener { snapshot, _ ->

                    listings = snapshot?.documents
                        ?.mapNotNull { doc ->

                            val parsed = doc.toObject(Listing::class.java)
                                ?: return@mapNotNull null

                            val oldCrop = doc.getString("vegetable").orEmpty()
                            val oldPhoto = doc.getString("photoUrl")

                            parsed.copy(
                                id = doc.id,

                                crop = parsed.crop.ifBlank {
                                    normalizeLegacyCrop(oldCrop)
                                },

                                ownerName = parsed.ownerName.ifBlank {
                                    doc.getString("name").orEmpty()
                                },

                                village = parsed.village.ifBlank {
                                    doc.getString("location").orEmpty()
                                },

                                phone = parsed.phone.ifBlank {
                                    doc.getString("phone").orEmpty()
                                },

                                photoUrls = parsed.photoUrls.ifEmpty {
                                    if (oldPhoto.isNullOrBlank()) {
                                        emptyList()
                                    } else {
                                        listOf(oldPhoto)
                                    }
                                }
                            )
                        }
                        ?.sortedByDescending { it.createdAt }
                        ?: emptyList()
                }

        } else {
            listings = emptyList()
        }

        onDispose {
            registration?.remove()
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Leaf,
            secondary = Color(0xFFDB8B25),
            background = Color(0xFFF6FAF6),
            surface = Color.White
        )
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF6FAF6)
        ) {

            when {

                showSplash -> SplashScreen()

                showLanguageSelection -> LanguagePickerScreen(
                    selected = "en",
                    onSelect = { selected ->
                        languageCode = selected
                        prefs.edit()
                            .putString("language_code", selected)
                            .apply()
                        showLanguageSelection = false
                    },
                    firstLaunch = true
                )

                page == "language" -> LanguagePickerScreen(
                    selected = "en",
                    onSelect = { selected ->
                        languageCode = selected

                        prefs.edit()
                            .putString("language_code", selected)
                            .apply()

                        page = if (user == null) "home" else "settings"
                    },
                    firstLaunch = false
                )

                page == "forgot_password" && user == null -> ForgotPasswordScreen(
                    languageCode = languageCode,
                    initialEmail = forgotEmail,
                    busy = busy,
                    message = message,
                    onBack = {
                        page = "home"
                        message = ""
                    },
                    onSend = { emailAddress ->
                        forgotEmail = emailAddress

                        scope.launch {
                            busy = true
                            message = ""

                            try {
                                auth.sendPasswordResetEmail(
                                    emailAddress.trim()
                                ).await()

                                message = t("password_reset_sent")

                            } catch (e: Exception) {
                                message = t("password_reset_failed")
                            }

                            busy = false
                        }
                    }
                )
                user == null -> AuthScreen(
                    languageCode = languageCode,
                    busy = busy,
                    message = message,

                    onEmailAuth = { form, password, createAccount ->

                        scope.launch {
                            busy = true
                            message = ""

                            try {
                                val result = if (createAccount) {
                                    auth.createUserWithEmailAndPassword(
                                        form.email.trim(),
                                        password
                                    ).await()
                                } else {
                                    auth.signInWithEmailAndPassword(
                                        form.email.trim(),
                                        password
                                    ).await()
                                }

                                val account = result.user
                                    ?: error("ACCOUNT_NOT_LOADED")

                                if (createAccount) {
                                    saveProfile(db, account.uid, form)
                                    account.sendEmailVerification().await()
                                }

                                val profile = db.collection("users")
                                    .document(account.uid)
                                    .get()
                                    .await()

                                if (!createAccount) {
                                    val storedRole = profile.getString("role")?.lowercase()
                                    if (storedRole != form.role.lowercase()) {
                                        auth.signOut()
                                        error("WRONG_LOGIN_ROLE")
                                    }
                                }
                                role = profile.getString("role") ?: form.role
                                userName = profile.getString("name") ?: form.name

                                userProfile = mapOf(
                                    "village" to (profile.getString("village") ?: form.village),
                                    "district" to (profile.getString("district") ?: form.district),
                                    "state" to (profile.getString("state") ?: form.state),
                                    "phone" to (profile.getString("phone") ?: form.phone)
                                )

                                user = account

                                if (createAccount) {
                                    message = t("email_verification")
                                }

                            } catch (e: Exception) {
                                message = t("authentication_failed")
                            }

                            busy = false
                        }
                    },

                    onGoogleAuth = { credential, form, googlePassword, createAccount ->

    scope.launch {
        busy = true
        message = ""

        try {
            val result = auth.signInWithCredential(credential).await()

            val account = result.user
                ?: error("GOOGLE_ACCOUNT_NOT_LOADED")

            val profileRef = db.collection("users")
                .document(account.uid)

            val profile = profileRef.get().await()

            val isNewFirebaseUser =
                result.additionalUserInfo?.isNewUser ?: !profile.exists()

            if (createAccount && (!isNewFirebaseUser || profile.exists())) {
                auth.signOut()
                error("ACCOUNT_ALREADY_EXISTS")
            }

            if (!createAccount && (isNewFirebaseUser || !profile.exists())) {
                auth.signOut()
                error("ACCOUNT_NOT_FOUND")
            }

            if (createAccount) {

                if (
                    isValidPassword(googlePassword) &&
                    !account.email.isNullOrBlank() &&
                    account.providerData.none {
                        it.providerId == EmailAuthProvider.PROVIDER_ID
                    }
                ) {
                    account.linkWithCredential(
                        EmailAuthProvider.getCredential(
                            account.email!!,
                            googlePassword
                        )
                    ).await()
                }

                saveProfile(
                    db,
                    account.uid,
                    form.copy(
                        name = form.name.ifBlank {
                            account.displayName.orEmpty()
                        },
                        email = account.email.orEmpty()
                    )
                )
            }

            val refreshed = profileRef.get().await()

            if (!createAccount) {
                val storedRole = refreshed.getString("role")?.lowercase()
                if (storedRole != form.role.lowercase()) {
                    auth.signOut()
                    error("WRONG_LOGIN_ROLE")
                }
            }
            role = refreshed.getString("role") ?: form.role

            userName = refreshed.getString("name")
                ?: account.displayName.orEmpty()

            userProfile = mapOf(
                "village" to refreshed.getString("village").orEmpty(),
                "district" to refreshed.getString("district").orEmpty(),
                "state" to (refreshed.getString("state") ?: "West Bengal"),
                "phone" to refreshed.getString("phone").orEmpty()
            )

            user = account

        } catch (e: Exception) {
            message = t("google_authentication_failed")
        }

        busy = false
    }
},

                    onPhoneAuth = { credential, form, signupPassword ->

                        scope.launch {
                            busy = true
                            message = ""

                            try {
                                val result = auth.signInWithCredential(credential).await()

                                val account = result.user
                                    ?: error("PHONE_ACCOUNT_NOT_LOADED")

                                val profileRef = db.collection("users")
                                    .document(account.uid)

                                var profile = profileRef.get().await()
                                val isExistingProfile = profile.exists()

                                if (!profile.exists()) {

                                    if (
                                        form.email.isNotBlank() &&
                                        isValidPassword(signupPassword)
                                    ) {
                                        account.linkWithCredential(
                                            EmailAuthProvider.getCredential(
                                                form.email.trim(),
                                                signupPassword
                                            )
                                        ).await()
                                    }

                                    saveProfile(db, account.uid, form)
                                    profile = profileRef.get().await()
                                }

                                if (isExistingProfile) {
                                    val storedRole = profile.getString("role")?.lowercase()
                                    if (storedRole != form.role.lowercase()) {
                                        auth.signOut()
                                        error("WRONG_LOGIN_ROLE")
                                    }
                                }
                                role = profile.getString("role") ?: form.role
                                userName = profile.getString("name") ?: form.name

                                userProfile = mapOf(
                                    "village" to (profile.getString("village") ?: form.village),
                                    "district" to (profile.getString("district") ?: form.district),
                                    "state" to (profile.getString("state") ?: form.state),
                                    "phone" to (profile.getString("phone") ?: form.phone)
                                )

                                user = account

                            } catch (e: Exception) {
                                message = t("otp_verification_failed")
                            }

                            busy = false
                        }
                    },

                    onChangeLanguage = {
                        page = "language"
                    },

                    onForgotPassword = { emailAddress ->
                    forgotEmail = emailAddress
                    message = ""
                    page = "forgot_password"
                }
                )

                else -> Scaffold(

                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    if (languageCode == "en") {
                                        "KrishiBondhu"
                                    } else {
                                        "KrishiBondhu"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = Leaf
                                )
                            },

                            actions = {
                                TextButton(
                                    onClick = { page = "settings" }
                                ) {
                                    Text(t("settings"))
                                }

                                IconButton(
                                    onClick = {
                                        auth.signOut()
                                        user = null
                                        page = "home"
                                        editing = null
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Logout,
                                        t("sign_out")
                                    )
                                }
                            }
                        )
                    },

                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {

                            NavigationBarItem(
                                selected = page == "home",
                                onClick = { page = "home" },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text(t("home")) }
                            )

                            NavigationBarItem(
                                selected = page == "browse",
                                onClick = { page = "browse" },
                                icon = { Icon(Icons.Default.Storefront, null) },
                                label = {
                                    Text(
                                        if (role == "farmer") {
                                            t("buyer_requests")
                                        } else {
                                            t("browse")
                                        }
                                    )
                                }
                            )

                            NavigationBarItem(
                                selected = page == "post",
                                onClick = {
                                    editing = null
                                    page = "post"
                                },
                                icon = { Icon(Icons.Default.AddCircle, null) },
                                label = {
                                    Text(
                                        if (role == "farmer") {
                                            t("post_crop")
                                        } else {
                                            t("post_requirement")
                                        }
                                    )
                                }
                            )

                            NavigationBarItem(
                                selected = page == "mine",
                                onClick = { page = "mine" },
                                icon = { Icon(Icons.Default.Inventory2, null) },
                                label = {
                                    Text(
                                        if (role == "farmer") {
                                            t("my_listings")
                                        } else {
                                            t("my_requests")
                                        }
                                    )
                                }
                            )

                            NavigationBarItem(
                                selected = page == "doctor",
                                onClick = { page = "doctor" },
                                icon = { Icon(Icons.Default.Spa, null) },
                                label = { Text(t("ai_doctor")) }
                            )
                        }
                    }

                ) { padding ->

                    Box(Modifier.padding(padding)) {

                        when (page) {

                            "post" -> ListingForm(
                                languageCode = languageCode,
                                role = role,
                                existing = editing,
                                busy = busy,
                                message = message,
                                userProfile = userProfile,

                                onCancel = {
                                    editing = null
                                    page = "mine"
                                },

                                onSubmit = { draft, uris, bitmaps, removedPhotoUrls ->

                                    scope.launch {
                                        busy = true
                                        message = ""

                                        try {
                                            val uid = user?.uid
                                                ?: error("Please log in again")

                                            val old = editing

                                            val urls = old?.photoUrls
                                                ?.filterNot { it in removedPhotoUrls }
                                                ?.toMutableList()
                                                ?: mutableListOf()

                                            // Keep photo IDs aligned with photo URLs.
                                            // Empty IDs support older listings.
                                            val publicIds = old?.photoUrls
                                                ?.mapIndexed { index, url ->
                                                    if (url in removedPhotoUrls) {
                                                        null
                                                    } else {
                                                        old.photoPublicIds
                                                            .getOrNull(index)
                                                            .orEmpty()
                                                    }
                                                }
                                                ?.filterNotNull()
                                                ?.toMutableList()
                                                ?: mutableListOf()

                                            // GALLERY UPLOAD

                                            uris.forEach { uri ->

                                                val bytes = context.contentResolver
                                                    .openInputStream(uri)
                                                    ?.use { it.readBytes() }
                                                    ?: error("Could not read selected image.")

                                                val mime = context.contentResolver
                                                    .getType(uri)
                                                    ?: "image/jpeg"

                                                require(
                                                    mime in listOf(
                                                        "image/jpeg",
                                                        "image/png",
                                                        "image/webp"
                                                    )
                                                ) {
                                                    "Please select a JPG, PNG or WEBP image."
                                                }

                                                val uploaded = uploadToCloudinary(
                                                    bytes,
                                                    "crop_${UUID.randomUUID()}",
                                                    mime
                                                )

                                                urls.add(uploaded.secureUrl)
                                                publicIds.add(uploaded.publicId)
                                            }

                                            // CAMERA IMAGE UPLOAD

                                            bitmaps.forEach { bitmap ->

                                                val bytes = ByteArrayOutputStream().use { output ->
                                                    bitmap.compress(
                                                        Bitmap.CompressFormat.JPEG,
                                                        86,
                                                        output
                                                    )
                                                    output.toByteArray()
                                                }

                                                val uploaded = uploadToCloudinary(
                                                    bytes,
                                                    "crop_${UUID.randomUUID()}.jpg",
                                                    "image/jpeg"
                                                )

                                                urls.add(uploaded.secureUrl)
                                                publicIds.add(uploaded.publicId)
                                            }

                                            if (role == "farmer" && urls.isEmpty()) {
                                                error(t("photo_required"))
                                            }

                                            val profile = db.collection("users")
                                                .document(uid)
                                                .get()
                                                .await()

                                            val data = Listing(
                                                id = old?.id.orEmpty(),
                                                ownerId = uid,
                                                ownerName = profile.getString("name") ?: userName,
                                                role = role,
                                                crop = draft.crop,
                                                variety = draft.variety,
                                                quantity = draft.quantity,
                                                unit = draft.unit,
                                                price = draft.price,
                                                quality = draft.quality,
                                                harvestDate = draft.harvestDate,
                                                village = draft.village,
                                                district = draft.district,
                                                state = draft.state,
                                                phone = draft.phone,
                           pinCode = draft.pinCode,
                           postOffice = draft.postOffice,
                           policeStation = draft.policeStation,
                           block = draft.block,
            subDistrict = draft.subDistrict,
                                                description = draft.description,
                                                photoUrls = urls,
                                                photoPublicIds = publicIds,
                                                status = old?.status ?: "available",
                                                createdAt = old?.createdAt
                                                    ?: System.currentTimeMillis()
                                            )

                                            val ref = if (old == null) {
                                                db.collection("listings").document()
                                            } else {
                                                db.collection("listings").document(old.id)
                                            }

                                            ref.set(data).await()

                                            editing = null
                                            message = t("saved")
                                            page = "mine"

                                        } catch (e: Exception) {
                                            message = t("listing_save_failed")
                                        }

                                        busy = false
                                    }
                                }
                            )

                            "browse" -> MarketplaceScreen(
                                languageCode,
                                listings,
                                user?.uid.orEmpty(),
                                role,
                                onContact = { phone ->
                                    openDialer(context, phone)
                                },
                                onWhatsApp = { phone ->
                                    openWhatsApp(context, phone)
                                }
                            )

                            "mine" -> MyListingsScreen(
                                languageCode,
                                if (role == "farmer") {
                                    t("my_listings")
                                } else {
                                    t("my_requests")
                                },
                                listings.filter { it.ownerId == user?.uid },
                                user?.uid.orEmpty(),
                                message,

                                onEdit = {
                                    editing = it
                                    page = "post"
                                },

                                onDelete = { item ->
                                    message = t("listing_delete_progress")
                                    scope.launch {
                                        try {
                                            val result = deleteListingFromBackend(item.id)

                                            message = "Listing deleted successfully. " +
                                                "${result.optInt("deletedImages", 0)} image(s) removed."

                                        } catch (e: Exception) {
                                            message = t("listing_delete_failed")
                                        }
                                    }
                                },

                                onStatus = { item, status ->
                                    scope.launch {
                                        runCatching {
                                            db.collection("listings")
                                                .document(item.id)
                                                .update("status", status)
                                                .await()
                                        }
                                    }
                                }
                            )

                            "doctor" -> AiCropDoctorScreen(languageCode)

                            "settings" -> SettingsScreen(
                                languageCode,
                                userName,
                                role,
                                t,
                                busy,
                                message,

                                onLanguage = {
                                    page = "language"
                                },

                                onSavePassword = {
                                        emailAddress,
                                        currentPassword,
                                        newPassword ->

                                    scope.launch {
                                        busy = true
                                        message = ""

                                        try {
                                            val account = auth.currentUser
                                                ?: error("SIGN_IN_AGAIN")

                                            val hasEmailLogin =
                                                account.providerData.any {
                                                    it.providerId == EmailAuthProvider.PROVIDER_ID
                                                }

                                            if (hasEmailLogin) {

                                                val existingEmail =
                                                    account.email ?: emailAddress

                                                require(
                                                    existingEmail.isNotBlank() &&
                                                            currentPassword.isNotBlank()
                                                ) {
                                                    "CURRENT_PASSWORD_REQUIRED"
                                                }

                                                account.reauthenticate(
                                                    EmailAuthProvider.getCredential(
                                                        existingEmail,
                                                        currentPassword
                                                    )
                                                ).await()

                                                account.updatePassword(newPassword).await()

                                            } else {

                                                require(emailAddress.contains("@")) {
                                                    "VALID_EMAIL_REQUIRED"
                                                }

                                                account.linkWithCredential(
                                                    EmailAuthProvider.getCredential(
                                                        emailAddress.trim(),
                                                        newPassword
                                                    )
                                                ).await()
                                            }

                                            message = t("password_update_success")

                                        } catch (e: Exception) {
                                            message = t("password_update_failed")
                                        }

                                        busy = false
                                    }
                                }
                            )

                            else -> HomeScreen(
                                languageCode,
                                userName,
                                role,
                                user?.uid.orEmpty(),
                                listings,
                                t,
                                onBrowse = { page = "browse" },
                                onPost = {
                                    editing = null
                                    page = "post"
                                },
                                onDoctor = { page = "doctor" }
                            )
                        }
                    }
                }
            }
        }
    }
}

// LEGACY CROP CONVERSION

private fun normalizeLegacyCrop(raw: String): String {

    val value = raw.substringAfterLast("/")
        .trim()
        .ifBlank { raw.trim() }

    return when (value.lowercase(Locale.ROOT)) {

        "à¦§à¦¾à¦¨", "paddy", "rice" -> "Paddy"
        "à¦—à¦®", "wheat" -> "Wheat"
        "à¦­à§à¦Ÿà§à¦Ÿà¦¾", "maize", "corn" -> "Maize"
        "à¦œà§‹à¦¯à¦¼à¦¾à¦°", "à¦œà§‹à§Ÿà¦¾à¦°", "sorghum", "jowar" -> "Sorghum / Jowar"
        "à¦¬à¦¾à¦œà¦°à¦¾", "pearl millet", "bajra" -> "Pearl millet / Bajra"
        "à¦°à¦¾à¦—à¦¿", "ragi", "finger millet" -> "Finger millet / Ragi"
        "à¦¯à¦¬", "barley" -> "Barley"
        "à¦†à¦²à§", "potato" -> "Potato"
        "à¦ªà§‡à¦à¦¯à¦¼à¦¾à¦œ", "à¦ªà§‡à¦à§Ÿà¦¾à¦œ", "onion" -> "Onion"
        "à¦Ÿà¦®à§‡à¦Ÿà§‹", "tomato" -> "Tomato"
        "à¦¬à§‡à¦—à§à¦¨", "brinjal", "eggplant" -> "Brinjal"
        "à¦®à§à¦¡à¦¼à¦¿", "à¦®à§à§œà¦¿", "puffed rice", "muri" -> "Puffed rice / Muri"
        "à¦šà¦¿à¦à¦¡à¦¼à§‡", "à¦šà¦¿à¦à§œà§‡", "flattened rice", "chire" -> "Flattened rice / Chire"
        "à¦–à¦‡", "popped rice", "khoi" -> "Popped rice / Khoi"
        "à¦¸à¦°à¦¿à¦·à¦¾", "à¦¸à¦°à¦·à§‡", "mustard" -> "Mustard"

        else -> value
    }
}

// SAVE PROFILE

private suspend fun saveProfile(
    db: FirebaseFirestore,
    uid: String,
    form: UserForm
) {
    db.collection("users")
        .document(uid)
        .set(
            mapOf(
                "name" to form.name.trim(),
                "role" to form.role,
                "phone" to form.phone.trim(),
                "email" to form.email.trim(),
                "village" to form.village.trim(),
                "district" to form.district.trim(),
                "state" to form.state.trim(),
                "createdAt" to System.currentTimeMillis()
            )
        )
        .await()
}

// LANGUAGE PICKER

@Composable
fun LanguagePickerScreen(
    selected: String,
    onSelect: (String) -> Unit,
    firstLaunch: Boolean
) {
    var current by remember(selected) {
        mutableStateOf(selected)
    }

    val context = LocalContext.current

    LaunchedEffect(current) {
        val translationLanguage = if (current == "en") "bn" else current
        if (translationLanguage.isNotBlank()) {
            runCatching {
                syncLanguagePickerTranslations(context, translationLanguage)
            }
        }
    }

    val pickerText: (String, String) -> String = { key, english ->
        val translationLanguage = if (current == "en") "bn" else current
        val translated = TranslationCache.get(translationLanguage, key)
            ?: bundledTranslations[translationLanguage]?.get(key)
        if (translated.isNullOrBlank() ||
            translated.equals(english, ignoreCase = true)
        ) english else "$english ($translated)"
    }

    val localizedBrand = mapOf(
        "as" to "কৃষিবন্ধু", "bn" to "কৃষিবন্ধু",
        "brx" to "कृषिबन्धु", "doi" to "कृषिबंधु",
        "gu" to "કૃષિબંધુ", "hi" to "कृषिबंधु",
        "kn" to "ಕೃಷಿಬಂಧು", "ks" to "کریشی بندھو",
        "kok" to "कृषीबंधु", "mai" to "कृषिबन्धु",
        "ml" to "കൃഷിബന്ധു", "mni" to "ꯀ꯭ꯔꯤꯁꯤꯕꯟꯙꯨ",
        "mr" to "कृषिबंधू", "ne" to "कृषिबन्धु",
        "or" to "କୃଷିବନ୍ଧୁ", "pa" to "ਕ੍ਰਿਸ਼ੀਬੰਧੂ",
        "sa" to "कृषिबन्धुः", "sat" to "ᱠᱨᱤᱥᱤᱵᱚᱱᱫᱷᱩ",
        "sd" to "ڪِرشي ٻَنڌُو", "ta" to "கிரிஷிபந்து",
        "te" to "కృషిబంధు", "ur" to "کریشی بندھو"
    )

    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredLanguages = appLanguages.filter { language ->
        language.nativeName.contains(searchQuery.trim(), ignoreCase = true) ||
        language.englishName.contains(searchQuery.trim(), ignoreCase = true) ||
        language.code.contains(searchQuery.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F2))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {

        // App Branding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(
                    id = R.drawable.ic_launcher_foreground
                ),
                contentDescription = "KrishiBondhu App Logo",
                modifier = Modifier.size(100.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )

            Text(
                text = "KrishiBondhu (${localizedBrand[if (current == "en") "bn" else current] ?: localizedBrand["bn"]})",
                style = MaterialTheme.typography.headlineMedium,
                color = Leaf,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = pickerText("language_picker_tagline", "Your Language, Your Comfort"),
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = pickerText("choose_language", "Choose Your Language"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF183D27)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = pickerText("language_picker_instruction", "Select your preferred language to continue."),
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(18.dp))

        // Search Language
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(pickerText("search_language", "Search language"))
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = pickerText("search_action", "Search"))
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Leaf,
                cursorColor = Leaf
            )
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "${filteredLanguages.size} Languages Available (${filteredLanguages.size}টি ভাষা উপলব্ধ / ${filteredLanguages.size} भाषाएँ उपलब्ध)",
            color = Leaf,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(8.dp))

        // Language Cards
        filteredLanguages.forEach { language ->

            val isSelected = current == language.code

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                onClick = {
                    current = language.code
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        Color(0xFFE1F1E3)
                    } else {
                        Color.White
                    }
                ),
                border = if (isSelected) {
                    androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        Leaf
                    )
                } else {
                    null
                },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = isSelected,
                        onClick = {
                            current = language.code
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Leaf
                        )
                    )

                    Spacer(Modifier.width(10.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
    text = language.nativeName,
    fontWeight = FontWeight.Bold,
    color = Color(0xFF183D27),
    style = MaterialTheme.typography.titleMedium
)
if (language.code != "en") {
    Text(
        text = language.englishName,
        color = Color.Gray,
        style = MaterialTheme.typography.bodySmall
    )
}
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = Leaf
                        )
                    }
                }
            }
        }

        if (filteredLanguages.isEmpty()) {
            Text(
                text = "No language found. Try another search.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 25.dp),
                color = Color.Gray
            )
        }

        Spacer(Modifier.height(18.dp))

        // Continue / Save Button
        Button(
            onClick = {
                onSelect(current)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Leaf
            )
        ) {
            Text(
                text = if (firstLaunch) {
                    uiText(current, "continue")
                } else {
                    uiText(current, "save_language")
                },
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

// FORGOT PASSWORD SCREEN

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    languageCode: String,
    initialEmail: String,
    busy: Boolean,
    message: String,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }

    val t: (String) -> String = { key -> uiText(languageCode, key) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAF5EC),
                        Color.White
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(
                t("back_to_login"),
                color = Leaf
            )
        }

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(Pale, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("ðŸ”", fontSize = 34.sp)
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    t("forgot_password_title"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    t("forgot_password_instruction"),
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(28.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(
                            t("email_address")
                        )
                    },
                    placeholder = {
                        Text("example@email.com")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    enabled = !busy
                )

                Spacer(Modifier.height(20.dp))

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = if (
                            message.contains("sent", ignoreCase = true) ||
                            message.contains("à¦ªà¦¾à¦ à¦¾à¦¨à§‹", ignoreCase = true)
                        ) Color(0xFF176B3A)
                        else MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(16.dp))
                }

                Button(
                    onClick = {
                        onSend(email.trim())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !busy && email.contains("@"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Leaf
                    )
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            t("send_reset_link"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                TextButton(
                    onClick = onBack,
                    enabled = !busy
                ) {
                    Text(
                        t("back_to_login"),
                        color = Leaf
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "KrishiBondhu",
            color = Leaf,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

// AUTH SCREEN

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    languageCode: String,
    busy: Boolean,
    message: String,
    onEmailAuth: (UserForm, String, Boolean) -> Unit,
    onGoogleAuth: (AuthCredential, UserForm, String, Boolean) -> Unit,
    onPhoneAuth: (PhoneAuthCredential, UserForm, String) -> Unit,
    onChangeLanguage: () -> Unit,
    onForgotPassword: (String) -> Unit
) {

    val context = LocalContext.current
    val activity = context as? Activity

    var createAccount by remember { mutableStateOf(false) }
    var authMethod by remember { mutableStateOf("email") }

    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("farmer") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("West Bengal") }

    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var authMessage by remember { mutableStateOf("") }
    var otpSending by remember { mutableStateOf(false) }

    val t: (String) -> String = { key ->
        uiText(languageCode, key)
    }

    val form = {
        UserForm(name, role, phone, email, village, district, state)
    }

    val googleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            try {
                val account = GoogleSignIn
                    .getSignedInAccountFromIntent(result.data)
                    .getResult(ApiException::class.java)

                val credential = GoogleAuthProvider.getCredential(
                    account.idToken,
                    null
                )

                onGoogleAuth(credential, form(), password, createAccount)

            } catch (e: Exception) {
                authMessage = e.localizedMessage
                    ?: uiText(languageCode, "google_signin_failed")
            }
        }
    }

    fun sendOtp() {

        if (
            !phone.trim().startsWith("+") ||
            phone.trim().filter { it.isDigit() }.length < 10 ||
            activity == null
        ) {
            authMessage =
                "Enter a valid mobile number with country code, e.g. +919876543210"
            return
        }

        otpSending = true
        authMessage = ""

        val options = PhoneAuthOptions.newBuilder(
            FirebaseAuth.getInstance()
        )
            .setPhoneNumber(phone.trim())
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(
                object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    override fun onVerificationCompleted(
                        credential: PhoneAuthCredential
                    ) {
                        otpSending = false
                        onPhoneAuth(credential, form(), password)
                    }

                    override fun onVerificationFailed(
                        e: com.google.firebase.FirebaseException
                    ) {
                        otpSending = false
                        authMessage = e.localizedMessage
                            ?: uiText(languageCode, "otp_send_failed")
                    }

                    override fun onCodeSent(
                        id: String,
                        token: PhoneAuthProvider.ForceResendingToken
                    ) {
                        otpSending = false
                        verificationId = id
                        authMessage = uiText(languageCode, "otp_sent_to") + " $phone"
                    }
                }
            )
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE4F3E8),
                        Color(0xFFF5FAF6),
                        Color.White
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onChangeLanguage) {
                Icon(Icons.Default.Language, null)
                Spacer(Modifier.width(5.dp))
                Text(t("change_language"))
            }
        }
        Spacer(Modifier.height(8.dp))

        Text(
            text = "KrishiBondhu",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF14532D)
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = "Welcome to your farming community",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF52745D)
        )

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE8F5E9)
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(
                        id = R.drawable.krishibondhu_farmer
                    ),
                    contentDescription = "KrishiBondhu farmer illustration",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f).clickable { role = "farmer" },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (role == "farmer") Color(0xFFE1F2E5) else Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (role == "farmer") Color(0xFF176B3A) else Color(0xFFD8E5DC)
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🌾", style = MaterialTheme.typography.headlineMedium)
                    Text(t("farmer"), fontWeight = FontWeight.Bold, color = Color(0xFF176B3A))
                    Text(t("sell_your_crops"), style = MaterialTheme.typography.bodySmall)
                }
            }

            Card(
                modifier = Modifier.weight(1f).clickable { role = "buyer" },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (role == "buyer") Color(0xFFE1F2E5) else Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (role == "buyer") Color(0xFF176B3A) else Color(0xFFD8E5DC)
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🛒", style = MaterialTheme.typography.headlineMedium)
                    Text(t("buyer"), fontWeight = FontWeight.Bold, color = Color(0xFF176B3A))
                    Text(t("buy_fresh_products"), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEAF3ED)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = {
                        createAccount = false
                        authMessage = ""
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!createAccount) Color(0xFF176B3A) else Color.Transparent,
                        contentColor = if (!createAccount) Color.White else Color(0xFF315B40)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (!createAccount) 3.dp else 0.dp
                    )
                ) {
                    Text(t("login"), fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        createAccount = true
                        authMessage = ""
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (createAccount) Color(0xFF176B3A) else Color.Transparent,
                        contentColor = if (createAccount) Color.White else Color(0xFF315B40)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (createAccount) 3.dp else 0.dp
                    )
                ) {
                    Text(t("create_account"), fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = authMethod == "email",
                onClick = { authMethod = "email" },
                label = { Text(t("email_login")) },
                modifier = Modifier.weight(1f)
            )

            FilterChip(
                selected = authMethod == "phone",
                onClick = { authMethod = "phone" },
                label = { Text(t("mobile_otp")) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        FilterChip(
            selected = authMethod == "google",
            onClick = { authMethod = "google" },
            label = {
                Text(
                    "Continue with Google",
                    fontWeight = FontWeight.Bold
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFF8DCE8),
                selectedLabelColor = Color(0xFFAD1457),
                containerColor = Color(0xFFFFF0F5),
                labelColor = Color(0xFFAD1457)
            )
        )

        if (createAccount) {

            Text(
                t("profile"),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                fontWeight = FontWeight.Bold,
                color = Leaf
            )

            AuthField(t("full_name"), name, { name = it })
            AuthField(t("village"), village, { village = it })
            AuthField(t("district"), district, { district = it })
            AuthField(t("state"), state, { state = it })
        }

        if (createAccount || authMethod == "phone") {
            AuthField(
                t("mobile") + " (+91...)",
                phone,
                { phone = it },
                keyboard = KeyboardType.Phone
            )
        }

        if (authMethod == "email" || (authMethod == "phone" && createAccount)) {

            AuthField(
                t("email"),
                email,
                { email = it },
                keyboard = KeyboardType.Email
            )

            AuthField(
                t("password"),
                password,
                { password = it },
                password = true
            )

            if (createAccount) {
                PasswordRequirements(password, languageCode)

                AuthField(
                    t("confirm_password"),
                    confirmPassword,
                    { confirmPassword = it },
                    password = true
                )

                if (confirmPassword.isNotEmpty()) {
                    Text(
                        if (password == confirmPassword) t("passwords_match") else t("passwords_do_not_match"),
                        color = if (password == confirmPassword) Color(0xFF2E7D32) else Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (authMethod == "google" && createAccount) {

            AuthField(
                t("password"),
                password,
                { password = it },
                password = true
            )

            PasswordRequirements(password, languageCode)

            AuthField(
                t("confirm_password"),
                confirmPassword,
                { confirmPassword = it },
                password = true
            )

            if (confirmPassword.isNotEmpty()) {
                Text(
                    if (password == confirmPassword) t("passwords_match") else t("passwords_do_not_match"),
                    color = if (password == confirmPassword) Color(0xFF2E7D32) else Color.Red,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                t("google_password_note"),
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (authMethod == "phone") {

            Text(
                if (createAccount) t("phone_signup_note") else t("otp_note"),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )

            if (verificationId.isNotBlank()) {
                AuthField(
                    t("enter_otp"),
                    otp,
                    { otp = it },
                    keyboard = KeyboardType.Number
                )
            }

            if (verificationId.isBlank()) {

                OutlinedButton(
                    onClick = { sendOtp() },

                    enabled = !otpSending &&
                            phone.trim().startsWith("+") &&
                            phone.filter { it.isDigit() }.length >= 10 &&
                            (
                                    !createAccount ||
                                            (
                                                    email.contains("@") &&
                                                            (!createAccount || (isValidPassword(password) && password == confirmPassword)) &&
                                                            name.isNotBlank() &&
                                                            village.isNotBlank() &&
                                                            district.isNotBlank()
                                                    )
                                    ),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB9E4C9),
                        contentColor = Color(0xFF14532D),
                        disabledContainerColor = Color(0xFFE0E0E0),
                        disabledContentColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    if (otpSending) {
                        CircularProgressIndicator(
                            Modifier.size(17.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(t("send_otp"))
                    }
                }

            } else {

                Button(
                    onClick = {
                        try {
                            val credential = PhoneAuthProvider.getCredential(
                                verificationId,
                                otp.trim()
                            )

                            onPhoneAuth(credential, form(), password)

                        } catch (e: Exception) {
                            authMessage = e.localizedMessage ?: "Invalid OTP"
                        }
                    },

                    enabled = otp.length == 6 &&
                            !busy &&
                            (
                                    !createAccount ||
                                            (email.contains("@") && (!createAccount || (isValidPassword(password) && password == confirmPassword)))
                                    ),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB9E4C9),
                        contentColor = Color(0xFF14532D),
                        disabledContainerColor = Color(0xFFE0E0E0),
                        disabledContentColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(t("verify_otp"))
                }

                TextButton(
                    onClick = {
                        verificationId = ""
                        otp = ""
                        sendOtp()
                    }
                ) {
                    Text(t("resend_otp"))
                }
            }
        }

        if (authMethod == "email") {

            Button(
                onClick = {
                    onEmailAuth(form(), password, createAccount)
                },

                enabled = !busy &&
                        email.contains("@") &&
                        (!createAccount || (isValidPassword(password) && password == confirmPassword)) &&
                        (
                                !createAccount ||
                                        (
                                                name.isNotBlank() &&
                                                        village.isNotBlank() &&
                                                        district.isNotBlank() &&
                                                        phone.isNotBlank()
                                                )
                                ),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB9E4C9),
                    contentColor = Color(0xFF14532D),
                    disabledContainerColor = Color(0xFFE0E0E0),
                    disabledContentColor = Color.Gray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {

                if (busy) {
                    CircularProgressIndicator(
                        Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        if (createAccount) {
                            t("create_account")
                        } else {
                            t("login")
                        }
                    )
                }
            }

            if (createAccount) {
                Text(
                    t("email_verification"),
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 5.dp)
                )
            } else {

                TextButton(
                    onClick = {
                        if (email.contains("@")) {
                            onForgotPassword(email.trim())
                        } else {
                            authMessage = uiText(languageCode, "enter_email_first")
                        }
                    },
                    enabled = !busy
                ) {
                    Text(t("forgot_password"))
                }
            }
        }

        if (authMethod == "google") {

            Text(
                t("google_signup_note"),
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            OutlinedButton(
                onClick = {

                    val webClientIdResource = context.resources.getIdentifier(
                        "default_web_client_id",
                        "string",
                        context.packageName
                    )

                    if (webClientIdResource == 0) {

                        authMessage =
                            "Configure Google sign-in in Firebase and add google-services.json first."

                    } else {

                        val options = GoogleSignInOptions.Builder(
                            GoogleSignInOptions.DEFAULT_SIGN_IN
                        )
                            .requestIdToken(
                                context.getString(webClientIdResource)
                            )
                            .requestEmail()
                            .build()

                        val googleClient = GoogleSignIn.getClient(context, options)

                        googleClient.signOut().addOnCompleteListener {
                            googleLauncher.launch(googleClient.signInIntent)
                        }
                    }
                },

                enabled = !busy &&
                        (
                                !createAccount ||
                                        (
                                                name.isNotBlank() &&
                                                        village.isNotBlank() &&
                                                        district.isNotBlank() &&
                                                        phone.isNotBlank() &&
                                                        (!createAccount || (isValidPassword(password) && password == confirmPassword))
                                                )
                                ),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB9E4C9),
                    contentColor = Color(0xFF14532D),
                    disabledContainerColor = Color(0xFFE0E0E0),
                    disabledContentColor = Color.Gray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {

                Icon(Icons.Default.AccountCircle, null)
                Spacer(Modifier.width(8.dp))
                Text(t("google"))
            }
        }

        if (message.isNotBlank()) {
            Text(
                message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (authMessage.isNotBlank()) {
            Text(
                authMessage,
                color = if (authMessage.startsWith("OTP sent")) {
                    Leaf
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            t("secure_signin"),
            color = Color.Gray,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

// Live password requirement indicators
@Composable
private fun PasswordRequirements(password: String, languageCode: String) {
    val specialCharacters = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"

    val checks = listOf(
        uiText(languageCode, "password_min_length") to (password.length >= 8),
        uiText(languageCode, "password_uppercase") to (password.firstOrNull() in 'A'..'Z'),
        uiText(languageCode, "password_lowercase") to password.any { it in 'a'..'z' },
        uiText(languageCode, "password_number") to password.any { it in '0'..'9' },
        uiText(languageCode, "password_special") to password.any { it in specialCharacters },
        uiText(languageCode, "password_allowed_chars") to (
            password.isNotEmpty() && password.all {
                it in 'A'..'Z' || it in 'a'..'z' ||
                it in '0'..'9' || it in specialCharacters
            }
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 2.dp, bottom = 6.dp)
    ) {
        checks.forEach { (label, valid) ->
            Text(
                text = (if (valid) "âœ“ " else "â—‹ ") + label,
                color = if (valid) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    password: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        leadingIcon = {
            when {
                password -> Icon(Icons.Default.Lock, contentDescription = null)
                keyboard == KeyboardType.Email ->
                    Icon(Icons.Default.Email, contentDescription = null)
                keyboard == KeyboardType.Phone ->
                    Icon(Icons.Default.Phone, contentDescription = null)
                else -> Icon(Icons.Default.AccountCircle, contentDescription = null)
            }
        },
        trailingIcon = {
            if (password) {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Default.Visibility
                        else
                            Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible)
                            "Hide password" else "Show password"
                    )
                }
            }
        },
        visualTransformation = if (password && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF176B3A),
            unfocusedBorderColor = Color(0xFFD8E5DC),
            focusedLabelColor = Color(0xFF176B3A),
            cursorColor = Color(0xFF176B3A),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

// LISTING FORM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingForm(
    languageCode: String,
    role: String,
    existing: Listing?,
    busy: Boolean,
    message: String,
    userProfile: Map<String, String>,
    onCancel: () -> Unit,
    onSubmit: (ListingDraft, List<Uri>, List<Bitmap>, List<String>) -> Unit
) {

    val t: (String) -> String = { key ->
        uiText(languageCode, key)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val crops = cropCatalog.map { it.first }

    var crop by remember(existing?.id) {
        mutableStateOf(existing?.crop ?: "")
    }

    var customCrop by remember(existing?.id) {
        mutableStateOf("")
    }

    var variety by remember(existing?.id) {
        mutableStateOf(existing?.variety ?: "")
    }

    var quantity by remember(existing?.id) {
        mutableStateOf(
            existing?.quantity?.takeIf { it > 0 }?.toString() ?: ""
        )
    }

    var unit by remember(existing?.id) {
        mutableStateOf(existing?.unit ?: "kg")
    }

    var price by remember(existing?.id) {
        mutableStateOf(
            existing?.price?.takeIf { it > 0 }?.toString() ?: ""
        )
    }

    var quality by remember(existing?.id) {
        mutableStateOf(existing?.quality ?: "")
    }

    var harvestDate by remember(existing?.id) {
        mutableStateOf(existing?.harvestDate ?: "")
    }

    var village by remember(existing?.id, userProfile) {
        mutableStateOf(existing?.village ?: userProfile["village"].orEmpty())
    }

    var district by remember(existing?.id, userProfile) {
        mutableStateOf(existing?.district ?: userProfile["district"].orEmpty())
    }

    var state by remember(existing?.id, userProfile) {
        mutableStateOf(existing?.state ?: (userProfile["state"] ?: "West Bengal"))
    }

    var pinCode by remember(existing?.id, userProfile) {
        mutableStateOf(existing?.pinCode.orEmpty())
    }


var subDistrict by remember(existing?.id) {
        mutableStateOf(existing?.subDistrict.orEmpty())
    }

    var westBengalLocations by remember {
        mutableStateOf<List<LocationVillageRecord>>(emptyList())
    }

    var locationDataLoading by remember {
        mutableStateOf(true)
    }

    var westBengalPostOffices by remember {
        mutableStateOf<List<PostOfficeRecord>>(emptyList())
    }

    var westBengalBlocks by remember {
        mutableStateOf<List<BlockRecord>>(emptyList())
    }

    LaunchedEffect(context) {
        westBengalLocations = withContext(Dispatchers.IO) {
            runCatching {
                LocationData.loadWestBengal(context)
            }.getOrElse {
                emptyList()
            }
        }
                westBengalPostOffices = withContext(Dispatchers.IO) {
            runCatching {
                LocationData.loadWestBengalPostOffices(context)
            }.getOrElse {
                emptyList()
            }
        }
        westBengalBlocks = withContext(Dispatchers.IO) {
            runCatching {
                LocationData.loadWestBengalBlocks(context)
            }.getOrElse {
                emptyList()
            }
        }

        locationDataLoading = false
    }

    val westBengalDistricts = remember(westBengalLocations) {
        westBengalLocations
            .distinctBy { it.districtCode }
            .sortedBy { it.districtNameEnglish.lowercase() }
    }

    val selectedDistrictCode = remember(westBengalLocations, district) {
        westBengalLocations
            .firstOrNull { it.districtNameEnglish == district }
            ?.districtCode.orEmpty()
    }

    val westBengalSubDistricts = remember(westBengalLocations, selectedDistrictCode) {
        westBengalLocations
            .filter { it.districtCode == selectedDistrictCode }
            .distinctBy { it.subdistrictCode }
            .sortedBy { it.subdistrictNameEnglish.lowercase() }
    }

    val selectedSubDistrictCode = remember(westBengalSubDistricts, subDistrict) {
        westBengalSubDistricts
            .firstOrNull { it.subdistrictNameEnglish == subDistrict }
            ?.subdistrictCode.orEmpty()
    }

    val westBengalVillages = remember(
        westBengalLocations,
        selectedDistrictCode,
        selectedSubDistrictCode
    ) {
        westBengalLocations
            .filter {
                it.districtCode == selectedDistrictCode &&
                it.subdistrictCode == selectedSubDistrictCode
            }
            .distinctBy { it.villageCode }
            .sortedBy { it.villageNameEnglish.lowercase() }
    }
    val postOfficeDistrictName = when (district.trim().lowercase()) {
        "north 24 parganas" -> "24 PARAGANAS NORTH"
        "south 24 parganas" -> "24 PARAGANAS SOUTH"
        "dakshin dinajpur" -> "DINAJPUR DAKSHIN"
        "uttar dinajpur" -> "DINAJPUR UTTAR"
        "purba medinipur" -> "MEDINIPUR EAST"
        "paschim medinipur" -> "MEDINIPUR WEST"
        else -> district.trim()
    }

    val districtPostOffices = remember(westBengalPostOffices, postOfficeDistrictName) {
        westBengalPostOffices
            .filter { it.district.equals(postOfficeDistrictName, ignoreCase = true) }
            .map { it.officeName }
            .distinct()
            .sortedBy { it.lowercase() }
    }
    val districtBlocks = remember(westBengalBlocks, district) {
        westBengalBlocks
            .filter { it.district.equals(district.trim(), ignoreCase = true) }
            .map { it.block }
            .distinct()
            .sortedBy { it.lowercase() }
    }
    var postOffice by remember(existing?.id) {
        mutableStateOf(existing?.postOffice.orEmpty())
    }

    var policeStation by remember(existing?.id) {
        mutableStateOf(existing?.policeStation.orEmpty())
    }

    var block by remember(existing?.id) {
        mutableStateOf(existing?.block.orEmpty())
    }


    var phone by remember(existing?.id, userProfile) {
        mutableStateOf(existing?.phone ?: userProfile["phone"].orEmpty())
    }

    var description by remember(existing?.id) {
        mutableStateOf(existing?.description ?: "")
    }

    var cropMenu by remember { mutableStateOf(false) }
    var cropSearch by remember { mutableStateOf("") }
    var selectedCropCategory by remember { mutableStateOf("All") }
    var varietyMenu by remember { mutableStateOf(false) }
    var varietySearch by remember { mutableStateOf("") }
    var customVariety by remember(existing?.id) { mutableStateOf("") }
    var unitMenu by remember { mutableStateOf(false) }

    val selectedUris = remember(existing?.id) {
        mutableStateListOf<Uri>()
    }

    val capturedBitmaps = remember(existing?.id) {
        mutableStateListOf<Bitmap>()
    }

    val removedPhotoUrls = remember(existing?.id) {
        mutableStateListOf<String>()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedUris.addAll(uris)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) capturedBitmaps.add(bitmap)
    }

    val finalCrop = if (crop == "Other") {
        customCrop.trim()
    } else {
        crop.substringBefore(" (").trim()
    }

    val remainingOldPhotos = existing?.photoUrls.orEmpty()
        .filterNot { it in removedPhotoUrls }

    val hasPhoto = selectedUris.isNotEmpty() ||
            capturedBitmaps.isNotEmpty() ||
            remainingOldPhotos.isNotEmpty()

    val canPublish =
        crop.isNotBlank() &&
                (crop != "Other" || customCrop.isNotBlank()) &&
            (variety != "Others" || customVariety.isNotBlank()) &&
                (quantity.toDoubleOrNull() ?: 0.0) > 0 &&
                (price.toDoubleOrNull() ?: 0.0) > 0 &&
                village.isNotBlank() &&
                block.isNotBlank() &&
                postOffice.isNotBlank() &&
                policeStation.isNotBlank() &&
                district.isNotBlank() &&
                subDistrict.isNotBlank() &&
                state.isNotBlank() &&
                pinCode.length == 6 &&
                pinCode.all { it in '0'..'9' } &&
                phone.isNotBlank() &&
                (role != "farmer" || hasPhoto)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {

        Text(
            if (existing != null) {
                t("update")
            } else if (role == "farmer") {
                t("sell_crop")
            } else {
                t("buy_crop")
            },
            style = MaterialTheme.typography.headlineSmall,
            color = Leaf,
            fontWeight = FontWeight.Bold
        )

        Text(
            if (role == "farmer") t("buyer_will_see") else t("farmer_will_see"),
            color = Color.Gray
        )

        Spacer(Modifier.height(12.dp))

        Text(t("crop"), fontWeight = FontWeight.SemiBold)

        OutlinedButton(
            onClick = {
                cropSearch = ""
                selectedCropCategory = "All"
                cropMenu = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (crop.isBlank()) t("select_crop_product")
                else displayCropName(crop, languageCode),
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.ArrowDropDown, null)
        }

        if (cropMenu) {
            val categories = listOf("All") + cropCategoryCatalog.keys.toList()
            val categoryCrops = if (selectedCropCategory == "All") {
                crops
            } else {
                cropCategoryCatalog[selectedCropCategory].orEmpty()
            }

            val filteredCrops = categoryCrops.filter { item ->
                val query = cropSearch.trim()
                query.isBlank() ||
                    item.contains(query, ignoreCase = true) ||
                    displayCropName(item, languageCode).contains(query, ignoreCase = true)
            }

            AlertDialog(
                onDismissRequest = { cropMenu = false },
                title = { Text(t("select_crop_product")) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = cropSearch,
                            onValueChange = { cropSearch = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(t("search_crop")) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { category ->
                                FilterChip(
                                    selected = selectedCropCategory == category,
                                    onClick = { selectedCropCategory = category },
                                    label = { Text(displayCropCategory(category, languageCode)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        if (filteredCrops.isEmpty()) {
                            Text(t("no_crops_found"))
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 350.dp)) {
                                items(filteredCrops) { item ->
                                    TextButton(
                                        onClick = {
                                            crop = item
                                            cropMenu = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            displayCropName(item, languageCode),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { cropMenu = false }) {
                        Text(t("close"))
                    }
                }
            )
        }

        if (crop == "Other") {
            AppField(t("enter_crop_name"), customCrop) {
                customCrop = it
            }
        }

        OutlinedButton(
            onClick = {
                varietySearch = ""
                varietyMenu = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(displayVarietyName(variety, languageCode))
        }

        if (varietyMenu) {
            val varietyKeys = varietyCatalog.entries
                .firstOrNull { it.key.equals(crop, ignoreCase = true) }
                ?.value.orEmpty()

            val filteredVarieties = varietyKeys.filter { key ->
                val english = varietyEnglishStrings[key].orEmpty()
                val translated = uiText(languageCode, key)
                val query = varietySearch.trim()

                query.isBlank() ||
                    english.contains(query, ignoreCase = true) ||
                    translated.contains(query, ignoreCase = true)
            }

            AlertDialog(
                onDismissRequest = { varietyMenu = false },
                title = { Text(t("select_variety")) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = varietySearch,
                            onValueChange = { varietySearch = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(t("search_variety")) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        if (filteredVarieties.isEmpty()) {
                            Text(t("no_varieties_found"))
                        } else {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                items(filteredVarieties) { key ->
                                    TextButton(
                                        onClick = {
                                            variety = varietyEnglishStrings[key] ?: key
                                            customVariety = ""
                                            varietyMenu = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            uiText(languageCode, key),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                variety = "Others"
                                varietyMenu = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(t("others_enter_manually"))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { varietyMenu = false }) {
                        Text(t("close"))
                    }
                }
            )
        }

        if (variety == "Others") {
            AppField(t("enter_variety"), customVariety) {
                customVariety = it
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            AppField(
                t("quantity"),
                quantity,
                Modifier.weight(1f),
                KeyboardType.Decimal
            ) {
                quantity = it
            }

            Box(Modifier.weight(0.8f)) {

                OutlinedButton(
                    onClick = { unitMenu = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp)
                ) {
                    Text(displayUnit(unit, languageCode))
                    Icon(Icons.Default.ArrowDropDown, null)
                }

                DropdownMenu(
                    expanded = unitMenu,
                    onDismissRequest = { unitMenu = false }
                ) {

                    listOf(
                        "kg",
                        "quintal",
                        "tonne",
                        "bag",
                        "piece"
                    ).forEach { item ->

                        DropdownMenuItem(
                            text = {
                                Text(displayUnit(item, languageCode))
                            },
                            onClick = {
                                unit = item
                                unitMenu = false
                            }
                        )
                    }
                }
            }
        }

        AppField(
            t("price") + " (â‚¹)",
            price,
            keyboard = KeyboardType.Decimal
        ) {
            price = it
        }
        OutlinedTextField(
            value = "India",
            onValueChange = {},
            readOnly = true,
            label = { Text(t("country") + " *", color = Color.Red) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            singleLine = true
        )

        LocationDropdown(
            label = t("state"),
            value = state,
            options = listOf("West Bengal"),
            enabled = !locationDataLoading,
            languageCode = languageCode
        ) {
            state = it
            district = ""
            subDistrict = ""
            block = ""
            postOffice = ""
            village = ""
        }

        LocationDropdown(
            label = t("district"),
            value = district,
            options = westBengalDistricts.map { it.districtNameEnglish },
            enabled = !locationDataLoading && state == "West Bengal",
            languageCode = languageCode
        ) {
            district = it
            subDistrict = ""
            block = ""
            postOffice = ""
            village = ""
        }

        LocationDropdown(
            label = t("sub_district"),
            value = subDistrict,
            options = westBengalSubDistricts.map { it.subdistrictNameEnglish },
            enabled = !locationDataLoading &&
                state == "West Bengal" &&
                district.isNotBlank(),
            languageCode = languageCode
        ) {
            subDistrict = it
            village = ""
        }

        LocationDropdown(
            label = t("block"),
            value = block,
            options = districtBlocks,
            enabled = !locationDataLoading &&
                state == "West Bengal" &&
                district.isNotBlank(),
            languageCode = languageCode
        ) {
            block = it
        }

        LocationDropdown(
            label = t("post_office"),
            value = postOffice,
            options = districtPostOffices,
            enabled = !locationDataLoading &&
                state == "West Bengal" &&
                district.isNotBlank(),
            languageCode = languageCode
        ) {
            postOffice = it
        }

        LocationDropdown(
            label = t("village_location"),
            value = village,
            options = westBengalVillages.map { it.villageNameEnglish },
            enabled = !locationDataLoading &&
                state == "West Bengal" &&
                district.isNotBlank() &&
                subDistrict.isNotBlank(),
            languageCode = languageCode
        ) {
            village = it
        }

        OutlinedTextField(
            value = policeStation,
            onValueChange = { policeStation = it },
            label = { Text(buildAnnotatedString { append(t("police_station")); withStyle(SpanStyle(color = if (policeStation.isNotBlank()) Color(0xFF4CAF50) else Color.Red)) { append(" *") } }) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            singleLine = true
        )

        OutlinedTextField(
            value = pinCode,
            onValueChange = {
                pinCode = it.filter { digit -> digit in '0'..'9' }.take(6)
            },
            label = { Text(buildAnnotatedString { append(t("pin_code")); withStyle(SpanStyle(color = if (pinCode.length == 6 && pinCode.all { it in '0'..'9' }) Color(0xFF4CAF50) else Color.Red)) { append(" *") } }) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        AppField(
            t("contact"),
            phone,
            keyboard = KeyboardType.Phone
        ) {
            phone = it
        }

        AppField(
            t("description"),
            description,
            singleLine = false
        ) {
            description = it
        }

        if (role == "farmer") {

            Spacer(Modifier.height(8.dp))

            Text(t("photo"), fontWeight = FontWeight.Bold)

            Text(
                t("photo_instruction"),
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch("image/*")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Spacer(Modifier.width(5.dp))
                    Text(t("gallery"))
                }

                OutlinedButton(
                    onClick = {
                        cameraLauncher.launch(null)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, null)
                    Spacer(Modifier.width(5.dp))
                    Text(t("camera"))
                }
            }

            if (remainingOldPhotos.isNotEmpty()) {

                Text(
                    "${t("existing_photos")}: ${remainingOldPhotos.size}",
                    color = Leaf
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    remainingOldPhotos.forEach { url ->

                        Box {

                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier.size(82.dp),
                                contentScale = ContentScale.Crop
                            )

                            IconButton(
                                onClick = {
                                    removedPhotoUrls.add(url)
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    t("remove_photo"),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (
                selectedUris.isNotEmpty() ||
                capturedBitmaps.isNotEmpty()
            ) {
                Text(
                    "${t("new_photos")}: ${selectedUris.size + capturedBitmaps.size}",
                    color = Leaf
                )
            }
        }

        if (message.isNotBlank()) {
            Text(
                message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {

                val draft = ListingDraft(
                    finalCrop,
                    if (variety == "Others") customVariety.trim() else variety.trim(),
                    quantity.toDouble(),
                    unit,
                    price.toDouble(),
            "",
            "",
                    village.trim(),
                    district.trim(),
                    state.trim(),
                    phone.trim(),
                    description.trim(),
                    pinCode.trim(),
                    postOffice.trim(),
                    policeStation.trim(),
                    block.trim(),
                    subDistrict.trim()
                )

                onSubmit(
                    draft,
                    selectedUris.toList(),
                    capturedBitmaps.toList(),
                    removedPhotoUrls.toList()
                )
            },

            enabled = canPublish && !busy,
            modifier = Modifier.fillMaxWidth()
        ) {

            if (busy) {
                CircularProgressIndicator(
                    Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    if (existing != null) {
                        t("update")
                    } else {
                        t("publish")
                    }
                )
            }
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(t("cancel"))
        }
    }
}

// COMMON FIELD

@Composable
private fun AppField(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboard: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    onValue: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = modifier.padding(vertical = 4.dp),
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard)
    )
}

// HOME SCREEN

@Composable
fun HomeScreen(
    languageCode: String,
    userName: String,
    role: String,
    currentUserId: String,
    listings: List<Listing>,
    t: (String) -> String,
    onBrowse: () -> Unit,
    onPost: () -> Unit,
    onDoctor: () -> Unit
) {
    val isFarmer = role == "farmer"

    val mine = listings.filter {
        it.ownerId == currentUserId && it.role == role
    }

    val availableMine = mine.count {
        it.status == "available"
    }

    val otherRolePosts = listings.filter {
        it.role == if (isFarmer) "buyer" else "farmer"
    }

    val activeOther = otherRolePosts.count {
        it.status == "available"
    }

    val forest = Color(0xFF073B25)
    val primaryGreen = Color(0xFF176B3A)
    val freshGreen = Color(0xFF45A65A)
    val background = Color(0xFFF6FAF6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 20.dp)
    ) {

        // PREMIUM HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isFarmer) "FARMER DASHBOARD" else "BUYER DASHBOARD",
                    color = primaryGreen,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${t("welcome")}, $userName",
                    color = Ink,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE2F1E5), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isFarmer) Icons.Default.Agriculture
                    else Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = primaryGreen,
                    modifier = Modifier.size(27.dp)
                )
            }
        }

        // HERO CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = forest
            ),
            elevation = CardDefaults.cardElevation(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                forest,
                                primaryGreen,
                                Color(0xFF287D49)
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column {
                    Text(
                        text = if (isFarmer)
                            t("farmer_dashboard_title")
                        else
                            t("buyer_dashboard_title"),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = if (isFarmer)
                            t("farmer_dashboard_subtitle")
                        else
                            t("buyer_dashboard_subtitle"),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = onPost,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = forest
                        )
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isFarmer)
                                t("post_crop")
                            else
                                t("post_requirement"),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onBrowse,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color.White.copy(alpha = 0.7f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Search, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isFarmer)
                                t("buyer_requests")
                            else
                                t("browse_crops")
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ACTIVITY SECTION
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                t("your_activity"),
                color = Ink,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Icon(
                Icons.Default.Analytics,
                contentDescription = null,
                tint = primaryGreen
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MiniStat(
                "${mine.size}",
                if (isFarmer) t("my_listings") else t("my_requests"),
                Modifier.weight(1f)
            )

            MiniStat(
                "$availableMine",
                t("available"),
                Modifier.weight(1f)
            )

            MiniStat(
                "$activeOther",
                if (isFarmer)
                    t("active_buyer_requests")
                else
                    t("available_crops"),
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(25.dp))

        // MARKETPLACE PREVIEW
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (isFarmer)
                    t("latest_buyer_requests")
                else
                    t("latest_crops"),
                color = Ink,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onBrowse) {
                Text(
                    t("browse"),
                    color = primaryGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        val previews = otherRolePosts
            .filter { it.status == "available" }
            .take(3)

        if (previews.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = freshGreen,
                        modifier = Modifier.size(36.dp)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        t("no_listings"),
                        color = Color.Gray
                    )
                }
            }
        } else {
            previews.forEach { item ->
                ListingCard(
                    item,
                    languageCode,
                    currentUserId,
                    {},
                    {},
                    showContactActions = false
                )

                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        // AI AGRICULTURE ASSISTANT
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE5F3E8)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDoctor() }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Spa,
                        contentDescription = null,
                        tint = primaryGreen,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        t("ai_doctor"),
                        color = forest,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        t("ai_dashboard_hint"),
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = primaryGreen
                )
            }
        }
    }
}

@Composable
private fun MiniStat(
    value: String,
    title: String,
    modifier: Modifier
) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Leaf
            )
            Text(title, color = Color.Gray)
        }
    }
}

// MARKETPLACE SCREEN

@Composable
fun MarketplaceScreen(
    languageCode: String,
    listings: List<Listing>,
    currentUserId: String,
    role: String,
    onContact: (String) -> Unit,
    onWhatsApp: (String) -> Unit
) {

    val t: (String) -> String = { key ->
        uiText(languageCode, key)
    }

    var query by remember { mutableStateOf("") }
    var cropQuery by remember { mutableStateOf("") }
    var varietyQuery by remember { mutableStateOf("") }
    var selectedMarketplaceCategory by remember { mutableStateOf("All") }
    var categoryMenu by remember { mutableStateOf(false) }
    var maxPrice by remember { mutableStateOf("") }
    var minimumQuantity by remember { mutableStateOf("") }

    val counterpartRole = if (role == "buyer") "farmer" else "buyer"

    val myPosts = listings.filter {
        it.ownerId == currentUserId &&
                it.role == role &&
                it.status == "available"
    }

    val counterpartPosts = listings.filter {
        it.role == counterpartRole &&
                it.status == "available" &&
                it.ownerId != currentUserId
    }

    val matchedPosts = counterpartPosts.filter { candidate ->

        myPosts.any { own ->

            if (role == "buyer") {
                isFarmerOfferMatch(candidate, own)
            } else {
                isFarmerOfferMatch(own, candidate)
            }
        }
    }

    val matchedIds = matchedPosts.map { it.id }.toSet()

    val boardPosts = listings.filter { item ->

        item.id !in matchedIds &&
                item.status == "available" &&
                item.role == (if (role == "buyer") "farmer" else "buyer") &&

                (
                        query.isBlank() ||
                                listOf(
                                    item.crop,
                                    item.variety,
                                    item.village,
                                    item.district,
                                    item.state
                                ).any {
                                    it.contains(query, ignoreCase = true)
                                }
                        ) &&

                (
                        cropQuery.isBlank() ||
                                item.crop.contains(cropQuery, ignoreCase = true) ||
                                displayCropName(item.crop, languageCode).contains(cropQuery, ignoreCase = true)
                ) &&

                (
                        varietyQuery.isBlank() ||
                                item.variety.contains(varietyQuery, ignoreCase = true) ||
                                varietyEnglishStrings.entries.any { entry ->
                                    entry.value.equals(item.variety, ignoreCase = true) &&
                                            uiText(languageCode, entry.key).contains(varietyQuery, ignoreCase = true)
                                }
                ) &&

                (
                        selectedMarketplaceCategory == "All" ||
                                cropCategoryCatalog[selectedMarketplaceCategory]?.any {
                                    it.equals(item.crop, ignoreCase = true)
                                } == true
                ) &&

                (
                        role != "buyer" ||
                                maxPrice.toDoubleOrNull()?.let {
                                    item.price <= it
                                } != false
                        ) &&

                (
                        role != "buyer" ||
                                minimumQuantity.toDoubleOrNull()?.let {
                                    item.quantity >= it
                                } != false
                        )
    }.sortedByDescending { it.createdAt }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            if (role == "buyer") {
                t("all_listings")
            } else {
                t("buyer_requests")
            },
            style = MaterialTheme.typography.headlineSmall,
            color = Leaf,
            fontWeight = FontWeight.Bold
        )

        Text(
            t("market_intro"),
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
            query,
            { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            label = { Text(t("search")) },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )


        OutlinedTextField(
            cropQuery,
            { cropQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(t("crop")) },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )

        OutlinedTextField(
            varietyQuery,
            { varietyQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(t("variety")) },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )

        OutlinedButton(
            onClick = { categoryMenu = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("${t("category_label")}: ${displayCropCategory(selectedMarketplaceCategory, languageCode)}")
        }

        if (categoryMenu) {
            AlertDialog(
                onDismissRequest = { categoryMenu = false },
                title = { Text(t("select_crop_category")) },
                text = {
                    LazyColumn(modifier = Modifier.heightIn(max = 350.dp)) {
                        items(listOf("All") + cropCategoryCatalog.keys.toList()) { category ->
                            TextButton(
                                onClick = {
                                    selectedMarketplaceCategory = category
                                    categoryMenu = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(displayCropCategory(category, languageCode))
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { categoryMenu = false }) {
                        Text(t("close"))
                    }
                }
            )
        }

        if (role == "buyer") {

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    maxPrice,
                    { maxPrice = it },
                    modifier = Modifier.weight(1f),
                    label = { Text(t("max_price_filter")) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    minimumQuantity,
                    { minimumQuantity = it },
                    modifier = Modifier.weight(1f),
                    label = { Text(t("minimum_quantity_filter")) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {

            if (matchedPosts.isNotEmpty()) {

                item {
                    Text(
                        t("matched"),
                        style = MaterialTheme.typography.titleLarge,
                        color = Leaf,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Text(
                        t("matched_desc"),
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                items(
                    matchedPosts,
                    key = { "match-${it.id}" }
                ) { item ->

                    ListingCard(
                        item,
                        languageCode,
                        currentUserId,
                        { onContact(item.phone) },
                        { onWhatsApp(item.phone) }
                    )
                }
            }

            item {
                Text(
                    if (role == "buyer") {
                        t("all_listings")
                    } else {
                        t("buyer_requests")
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (boardPosts.isEmpty()) {

                item {
                    Text(
                        t("no_listings"),
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

            } else {

                items(
                    boardPosts,
                    key = { it.id }
                ) { item ->

                    ListingCard(
                        item,
                        languageCode,
                        currentUserId,
                        { onContact(item.phone) },
                        { onWhatsApp(item.phone) }
                    )
                }
            }
        }
    }
}

// MATCHING LOGIC

private fun isFarmerOfferMatch(
    farmerOffer: Listing,
    buyerRequirement: Listing
): Boolean {

    if (
        farmerOffer.role != "farmer" ||
        buyerRequirement.role != "buyer"
    ) return false

    if (
        !farmerOffer.status.equals("available", true) ||
        !buyerRequirement.status.equals("available", true)
    ) return false

    if (
        !farmerOffer.crop.trim()
            .equals(buyerRequirement.crop.trim(), ignoreCase = true)
    ) return false

    fun unitFactor(unit: String): Double? =
        when (unit.trim().lowercase(Locale.ROOT)) {

            "kg", "kilogram", "kilograms" -> 1.0
            "quintal", "quintals" -> 100.0
            "tonne", "tonnes", "ton", "tons" -> 1000.0

            else -> null
        }

    val farmerFactor = unitFactor(farmerOffer.unit)
    val buyerFactor = unitFactor(buyerRequirement.unit)

    val quantityEnough: Boolean
    val priceWithinLimit: Boolean

    if (farmerFactor != null && buyerFactor != null) {

        quantityEnough =
            farmerOffer.quantity * farmerFactor >=
                    buyerRequirement.quantity * buyerFactor

        priceWithinLimit =
            farmerOffer.price / farmerFactor <=
                    buyerRequirement.price / buyerFactor

    } else {

        if (!farmerOffer.unit.equals(
                buyerRequirement.unit,
                ignoreCase = true
            )
        ) return false

        quantityEnough =
            farmerOffer.quantity >= buyerRequirement.quantity

        priceWithinLimit =
            farmerOffer.price <= buyerRequirement.price
    }

    return quantityEnough && priceWithinLimit
}

// MY LISTINGS

@Composable
fun MyListingsScreen(
    languageCode: String,
    screenTitle: String,
    items: List<Listing>,
    currentUserId: String,
    message: String,
    onEdit: (Listing) -> Unit,
    onDelete: (Listing) -> Unit,
    onStatus: (Listing, String) -> Unit
) {

    val t: (String) -> String = { key ->
        uiText(languageCode, key)
    }

    var pendingDelete by remember { mutableStateOf<Listing?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            screenTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = Leaf,
            fontWeight = FontWeight.Bold
        )

        if (message.isNotBlank()) {
            Text(
                message,
                color = if (message.contains("failed", ignoreCase = true) ||
                    message.contains("error", ignoreCase = true)) {
                    Color.Red
                } else {
                    Leaf
                },
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        if (items.isEmpty()) {
            Text(
                t("no_listings"),
                color = Color.Gray,
                modifier = Modifier.padding(top = 20.dp)
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {

            items(items, key = { it.id }) { item ->

                ListingCard(
                    item,
                    languageCode,
                    currentUserId,
                    {},
                    {},
                    showContactActions = false
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                    OutlinedButton(
                        onClick = { onEdit(item) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, null)
                        Text(t("edit"))
                    }

                    OutlinedButton(
                        onClick = {
                            onStatus(
                                item,
                                if (item.status == "available") {
                                    "sold"
                                } else {
                                    "available"
                                }
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (item.status == "available") {
                                t("sold")
                            } else {
                                t("available")
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = { pendingDelete = item },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.Red
                        )
                    ) {
                        Icon(Icons.Default.Delete, null)
                        Text(t("delete"))
                    }
                }
            }
        }

        pendingDelete?.let { item ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { pendingDelete = null },
                title = {
                    Text(t("delete_listing"))
                },
                text = {
                    Text(
                        t("delete_listing_confirm")
                    )
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            pendingDelete = null
                            onDelete(item)
                        }
                    ) {
                        Text(t("delete"), color = Color.Red)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { pendingDelete = null }
                    ) {
                        Text(t("cancel"))
                    }
                }
            )
        }
    }
}

// UNIT DISPLAY

private fun displayUnit(
    unit: String,
    languageCode: String
): String {

    val key = when (unit.trim().lowercase(Locale.ROOT)) {

        "kg" -> "unit_kg"
        "quintal" -> "unit_quintal"
        "tonne", "ton" -> "unit_tonne"
        "bag" -> "unit_bag"
        "piece" -> "unit_piece"

        else -> return unit
    }

    return uiText(languageCode, key)
}

// LISTING CARD

@Composable
fun ListingCard(
    item: Listing,
    languageCode: String,
    currentUserId: String,
    onContact: () -> Unit,
    onWhatsApp: () -> Unit,
    showContactActions: Boolean = true
) {

    val t: (String) -> String = { key ->
        uiText(languageCode, key)
    }

    val isFarmer = item.role == "farmer"

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(Modifier.padding(14.dp)) {

            if (item.photoUrls.isNotEmpty()) {

                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),

                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    item.photoUrls.forEachIndexed { index, photoUrl ->

                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "${item.crop} photo ${index + 1}",
                            modifier = Modifier
                                .width(240.dp)
                                .height(180.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {

                Column(Modifier.weight(1f)) {

                    Text(
                        displayCropName(item.crop, languageCode),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )

                    Text(
                        if (isFarmer) {
                            t("farmer_offer")
                        } else {
                            t("buyer_requirement")
                        },
                        color = Leaf,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Text(
                    "â‚¹${item.price}/${displayUnit(item.unit, languageCode)}",
                    fontWeight = FontWeight.Bold,
                    color = Leaf,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            DetailLine(t("variety"), item.variety)

            DetailLine(
                t("quantity"),
                "${item.quantity} ${displayUnit(item.unit, languageCode)}"
            )


            DetailLine(
                t("village_location"),
                listOf(item.village, item.district, item.state)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
            )
            DetailLine("PIN Code", item.pinCode)
            DetailLine("Post Office", item.postOffice)
            DetailLine("Police Station", item.policeStation)
            DetailLine("Block / Sub-District", item.block)

            DetailLine(t("full_name"), item.ownerName)
            DetailLine(t("contact"), item.phone)
            DetailLine(t("description"), item.description)

            Text(
                "${t("status")}: ${
                    if (item.status == "available") {
                        t("available")
                    } else {
                        t("sold")
                    }
                }",
                color = if (item.status == "available") Leaf else Color.Gray,
                style = MaterialTheme.typography.labelMedium
            )

            if (
                showContactActions &&
                item.ownerId.isNotBlank() &&
                item.ownerId != currentUserId &&
                item.status == "available"
            ) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedButton(
                        onClick = onContact,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Call, null)
                        Spacer(Modifier.width(4.dp))
                        Text(t("call"))
                    }

                    OutlinedButton(
                        onClick = onWhatsApp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Chat, null)
                        Spacer(Modifier.width(4.dp))
                        Text(t("whatsapp"))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String
) {
    if (value.isNotBlank()) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.Top
        ) {

            Text(
                "$label: ",
                fontWeight = FontWeight.SemiBold,
                color = Color.DarkGray
            )

            Text(
                value,
                color = Color.DarkGray
            )
        }
    }
}

// SETTINGS SCREEN - FIXED CARD

@Composable
fun SettingsScreen(
    languageCode: String,
    userName: String,
    role: String,
    t: (String) -> String,
    busy: Boolean,
    message: String,
    onLanguage: () -> Unit,
    onSavePassword: (String, String, String) -> Unit
) {

    val language = appLanguages.firstOrNull {
        it.code == languageCode
    }

    val account = FirebaseAuth.getInstance().currentUser

    val hasEmailLogin = account?.providerData?.any {
        it.providerId == EmailAuthProvider.PROVIDER_ID
    } == true

    var email by remember {
        mutableStateOf(account?.email.orEmpty())
    }

    var currentPassword by remember {
        mutableStateOf("")
    }

    var newPassword by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var localMessage by remember {
        mutableStateOf("")
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {

        Text(
            t("settings"),
            style = MaterialTheme.typography.headlineSmall,
            color = Leaf,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(Modifier.padding(18.dp)) {

                Text(
                    t("profile"),
                    fontWeight = FontWeight.Bold,
                    color = Leaf
                )

                Text(userName)
                Text(t(role), color = Color.Gray)

                Text(
                    account?.email ?: account?.phoneNumber.orEmpty(),
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // FIXED: Card onClick is now a named parameter

        Card(
            onClick = onLanguage,

            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.Language,
                    contentDescription = "Language",
                    tint = Leaf
                )

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {

                    Text(
                        t("language"),
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        if (languageCode == "en") {
                            "English"
                        } else {
                            "${language?.nativeName ?: "English"} (${language?.englishName ?: "English"})"
                        },
                        color = Color.Gray
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                Text(
                    t("password_security"),
                    fontWeight = FontWeight.Bold,
                    color = Leaf
                )

                Text(
                    if (hasEmailLogin) {
                        t("change_password_help")
                    } else {
                        t("add_password_help")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                OutlinedTextField(
                    email,
                    { email = it },
                    label = { Text(t("email_address")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                if (hasEmailLogin) {

                    OutlinedTextField(
                        currentPassword,
                        { currentPassword = it },
                        label = { Text(t("current_password")) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }

                OutlinedTextField(
                    newPassword,
                    { newPassword = it },
                    label = { Text(t("new_password")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )

                PasswordRequirements(newPassword, languageCode)

                OutlinedTextField(
                    confirmPassword,
                    { confirmPassword = it },
                    label = { Text(t("confirm_password")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )

                Button(
                    onClick = {

                        localMessage = when {
                            !email.contains("@") ->
                                t("valid_email_required")

                            !isValidPassword(newPassword) ->
                                t("password_policy_invalid")

                            newPassword != confirmPassword ->
                                t("passwords_do_not_match")

                            else -> ""
                        }

                        if (localMessage.isBlank()) {
                            onSavePassword(
                                email,
                                currentPassword,
                                newPassword
                            )
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    enabled = !busy &&
                            isValidPassword(newPassword) &&
                            newPassword == confirmPassword
                ) {

                    if (busy) {

                        CircularProgressIndicator(
                            Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )

                    } else {

                        Text(
                            if (hasEmailLogin) {
                                t("update_password")
                            } else {
                                t("set_password")
                            }
                        )
                    }
                }

                if (localMessage.isNotBlank()) {
                    Text(
                        localMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (message.isNotBlank()) {

                    Text(
                        message,
                        color = if (
                            message.contains("success", true) ||
                            message.contains("saved", true)
                        ) {
                            Leaf
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        }

        Text(
            t("language_persistence_note"),
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

// PHONE AND WHATSAPP

private fun openDialer(
    context: Context,
    phone: String
) {

    val number = phone.trim()

    if (number.isNotBlank()) {
        context.startActivity(
            Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:$number")
            )
        )
    }
}

private fun openWhatsApp(
    context: Context,
    phone: String
) {

    val number = phone.filter {
        it.isDigit()
    }

    if (number.isNotBlank()) {

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/$number")
        )

        context.startActivity(intent)
    }
}
// Strong Password Validation
private fun isValidPassword(password: String): Boolean {
    if (password.length < 8) return false
    if (password.firstOrNull() !in 'A'..'Z') return false
    if (password.none { it in 'a'..'z' }) return false
    if (password.none { it in '0'..'9' }) return false

    val specialCharacters = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"

    if (password.none { it in specialCharacters }) return false

    return password.all {
        it in 'A'..'Z' ||
        it in 'a'..'z' ||
        it in '0'..'9' ||
        it in specialCharacters
    }
}

// KRISHIBONDHU SPLASH SCREEN

@Composable
private fun SplashScreen() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF073B25),
                        Color(0xFF116B3B),
                        Color(0xFF36A45B),
                        Color(0xFFEAF5E9)
                    )
                )
            )
    ) {

        // Decorative Background Circles
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.TopEnd)
                .background(
                    Color.White.copy(alpha = 0.07f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.BottomStart)
                .background(
                    Color.White.copy(alpha = 0.08f),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.weight(1f))

            // Logo Container
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .background(
                        Color.White.copy(alpha = 0.18f),
                        CircleShape
                    )
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.White,
                            CircleShape
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Image(
                        painter = painterResource(
                            id = R.drawable.ic_launcher_foreground
                        ),
                        contentDescription = "KrishiBondhu Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Text(
                text = "KrishiBondhu",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Your Trusted Farming Companion",
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .background(
                        Color.White.copy(alpha = 0.16f),
                        androidx.compose.foundation.shape.RoundedCornerShape(30.dp)
                    )
                    .padding(
                        horizontal = 20.dp,
                        vertical = 10.dp
                    )
            ) {
                Text(
                    text = "🌱  Growing Together, Growing Better",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.weight(1f))

            CircularProgressIndicator(
                modifier = Modifier.size(34.dp),
                color = Color.White,
                strokeWidth = 3.dp
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = "SMART FARMING • BETTER FUTURE",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(30.dp))
        }
    }
}





















