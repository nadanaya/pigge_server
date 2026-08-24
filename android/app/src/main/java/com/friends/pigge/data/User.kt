package com.friends.pigge.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 사용자 정보를 저장하는 데이터베이스 테이블
 * 테이블 이름: "users"
 */
@Entity(tableName = "users")
data class User(
        /**
         * 사용자의 고유 식별자이자 기본 키(Primary Key)
         * 예: "test@example.com"
         */
        @PrimaryKey
        val email: String,

        /**
         * 사용자 이름
         * 예: "홍길동"
         */
        val name: String,

        /**
         * 사용자 닉네임
         * 예: "피기프렌즈"
         */
        val nickname: String,

        /**
         * 사용자 생년월일
         * 예: "1999-01-01"
         */
        val birth: String,

        /**
         * 사용자 비밀번호 (주의: 실제 앱에서는 암호화하여 저장해야 합니다)
         * 예: "password123"
         */
        val pw: String
)


