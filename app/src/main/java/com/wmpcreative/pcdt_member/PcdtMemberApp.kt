package com.wmpcreative.pcdt_member

import android.app.Application
import com.wmpcreative.pcdt_member.data.api.createPcdtApi
import com.wmpcreative.pcdt_member.data.local.TokenStore
import com.wmpcreative.pcdt_member.data.repo.AuthRepository
import com.wmpcreative.pcdt_member.data.repo.MemberRepository

class PcdtMemberApp : Application() {
    lateinit var tokenStore: TokenStore
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var memberRepository: MemberRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(this)
        val api = createPcdtApi(tokenStore)
        authRepository = AuthRepository(api, tokenStore)
        memberRepository = MemberRepository(api, this)
    }
}

val Application.pcdtApp: PcdtMemberApp
    get() = this as PcdtMemberApp
