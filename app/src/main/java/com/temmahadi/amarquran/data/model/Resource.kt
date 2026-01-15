package com.temmahadi.amarquran.data.model

/**
 * A generic class that holds a value with its loading status.
 * Used to wrap data with loading/error states for UI consumption.
 */
sealed class Resource<T>(
    val data: T? = null,
    val message: String? = null
) {
    /**
     * Represents successful data retrieval
     */
    class Success<T>(data: T) : Resource<T>(data)
    
    /**
     * Represents an error state with optional cached data
     */
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    
    /**
     * Represents loading state with optional cached data
     */
    class Loading<T>(data: T? = null) : Resource<T>(data)
}

/**
 * Error messages in Bengali for user-friendly display
 */
object ErrorMessages {
    const val NETWORK_ERROR = "ইন্টারনেট সংযোগ নেই। অনুগ্রহ করে আবার চেষ্টা করুন।"
    const val SERVER_ERROR = "সার্ভারে সমস্যা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।"
    const val UNKNOWN_ERROR = "কিছু ভুল হয়েছে। আবার চেষ্টা করুন।"
    const val NO_DATA = "কোনো তথ্য পাওয়া যায়নি।"
    const val LOADING = "লোড হচ্ছে..."
}
