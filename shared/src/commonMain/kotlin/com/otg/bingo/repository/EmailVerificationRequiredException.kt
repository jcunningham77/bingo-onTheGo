package com.otg.bingo.repository

class EmailVerificationRequiredException(
    email: String,
) : Exception("A confirmation link has been sent to $email. Please check your inbox before signing in.")
