package com.revolut.prepare.main.data.impl

import com.revolut.prepare.main.data.KeyStoreRepository
import jakarta.inject.Inject

class KeyStoreRepositoryImpl @Inject constructor(): KeyStoreRepository {
    override val key: String
        get() = "52320407-47c22c3a05c1c88433e60630d" // TODO vsch взорвать

}