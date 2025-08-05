package com.example.signinwithgoogleandroid

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

object GoogleSignInManager {
    private var credentialManager: CredentialManager? = null

    suspend fun googleSignIn(
        context: Context,
        clientId: String,
        filterByAuthorizedAccounts: Boolean = false,
        doOnSuccess: (GoogleIdTokenCredential) -> Unit,
        doOnError: (Exception) -> Unit,
    ) {
        if (credentialManager == null) {
            credentialManager = CredentialManager.create(context)
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val result = credentialManager!!.getCredential(context, request)
            val credential = result.credential
            if (credential is androidx.credentials.CustomCredential &&
                credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                try {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    doOnSuccess(googleIdTokenCredential)
                } catch (e: GoogleIdTokenParsingException) {
                    doOnError(e)
                }
            } else {
                doOnError(Exception("Unexpected credential type"))
            }
        } catch (e: Exception) {
            Log.e("GoogleSignIn", "Exception during Google Sign-In", e)
            if (e is NoCredentialException && filterByAuthorizedAccounts) {

                // Retry with filterByAuthorizedAccounts = false
                googleSignIn(context, clientId, false, doOnSuccess, doOnError)
            } else {
                doOnError(e)
            }
        }
    }

    suspend fun signOut(context: Context) {
        if (credentialManager == null) {
            credentialManager = CredentialManager.create(context)
        }
        credentialManager?.clearCredentialState(ClearCredentialStateRequest())
    }
}
