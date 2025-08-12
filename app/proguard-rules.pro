# Keep Hilt classes
-keep class dagger.hilt.** { *; }
-keep class * extends javax.inject.Scope { *; }

# Keep Room classes
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * implements androidx.room.util.SneakyThrow { *; }

# Keep ViewModel classes
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep Compose classes
-keep class androidx.compose.** { *; }
-keep class * implements androidx.compose.runtime.MonotonicFrameClock { *; }

# Keep Coroutines classes
-keep class kotlinx.coroutines.** { *; }

# Keep Retrofit classes
-keep class * extends retrofit2.CallAdapter { *; }
-keep class * extends retrofit2.Converter { *; }

# Keep Gson classes
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory { *; }
-keep class * implements com.google.gson.JsonSerializer { *; }
-keep class * implements com.google.gson.JsonDeserializer { *; }

# Keep Firebase classes
-keep class com.google.firebase.** { *; }

# Keep SQLCipher classes
-keep class net.sqlcipher.** { *; }

# Keep WorkManager classes
-keep class androidx.work.** { *; }

# Keep DataStore classes
-keep class androidx.datastore.** { *; }

# Keep AndroidX Startup classes
-keep class androidx.startup.** { *; }

# Keep ViewModel Factory classes
-keep class **.ViewModelFactory { *; }

# Keep all classes that implement AndroidViewModel
-keep class * extends androidx.lifecycle.AndroidViewModel { *; }

# Keep all classes that implement ViewModel
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep all classes that implement ViewModelProvider.Factory
-keep class * implements androidx.lifecycle.ViewModelProvider.Factory { *; }

# Keep all classes that implement ViewModelProvider.NewInstanceFactory
-keep class * extends androidx.lifecycle.ViewModelProvider.NewInstanceFactory { *; }

# Keep all classes that implement ViewModelProvider.AndroidViewModelFactory
-keep class * extends androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory { *; }

# Keep all classes that implement ViewModelProvider.KeyedFactory
-keep class * implements androidx.lifecycle.ViewModelProvider.KeyedFactory { *; }