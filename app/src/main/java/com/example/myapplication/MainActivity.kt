package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    // 登录类型：0=账号登录，1=手机号登录
    private var loginType = 0
    // 手机号登录子方式：0=密码登录，1=验证码登录
    private var phoneLoginType = 0
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        const val CORRECT_CODE = "666"
        const val PREFS_NAME = "LoginPrefs"
        const val KEY_ACCOUNT = "account"
        const val KEY_PASSWORD = "password"
        const val KEY_REMEMBER_PASSWORD = "rememberPassword"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        UserManager.init(this)
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val etAccount = findViewById<EditText>(R.id.etAccount)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etCode = findViewById<EditText>(R.id.etCode)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGetCode = findViewById<Button>(R.id.btnGetCode)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val tabAccountLogin = findViewById<TextView>(R.id.tabAccountLogin)
        val tabPhoneLogin = findViewById<TextView>(R.id.tabPhoneLogin)
        val tabPhonePassword = findViewById<TextView>(R.id.tabPhonePassword)
        val tabPhoneCode = findViewById<TextView>(R.id.tabPhoneCode)
        val layoutPhoneSubTabs = findViewById<LinearLayout>(R.id.layoutPhoneSubTabs)
        val layoutPasswordLogin = findViewById<LinearLayout>(R.id.layoutPasswordLogin)
        val layoutCodeLogin = findViewById<LinearLayout>(R.id.layoutCodeLogin)
        val layoutRememberPassword = findViewById<LinearLayout>(R.id.layoutRememberPassword)
        val cbRememberPassword = findViewById<CheckBox>(R.id.cbRememberPassword)

        val purple500 = ContextCompat.getColor(this, R.color.purple_500)
        val lightPurple = ContextCompat.getColor(this, R.color.light_purple)
        val gray = ContextCompat.getColor(this, R.color.gray)
        val white = ContextCompat.getColor(this, R.color.white)

        // 检查是否记住密码，如果记住，自动填充
        loadSavedPassword(etAccount, etPassword, cbRememberPassword)

        // 切换到账号登录
        tabAccountLogin.setOnClickListener {
            if (loginType != 0) {
                loginType = 0
                updateLoginTypeUI(tabAccountLogin, tabPhoneLogin, layoutPhoneSubTabs,
                    layoutPasswordLogin, layoutCodeLogin, layoutRememberPassword,
                    etAccount, purple500, lightPurple, gray, white)
            }
        }

        // 切换到手机号登录
        tabPhoneLogin.setOnClickListener {
            if (loginType != 1) {
                loginType = 1
                phoneLoginType = 0
                updateLoginTypeUI(tabAccountLogin, tabPhoneLogin, layoutPhoneSubTabs,
                    layoutPasswordLogin, layoutCodeLogin, layoutRememberPassword,
                    etAccount, purple500, lightPurple, gray, white)
            }
        }

        // 手机号密码登录
        tabPhonePassword.setOnClickListener {
            if (phoneLoginType != 0) {
                phoneLoginType = 0
                updatePhoneLoginTypeUI(tabPhonePassword, tabPhoneCode,
                    layoutPasswordLogin, layoutCodeLogin, layoutRememberPassword,
                    purple500, lightPurple, gray, white)
            }
        }

        // 手机号验证码登录
        tabPhoneCode.setOnClickListener {
            if (phoneLoginType != 1) {
                phoneLoginType = 1
                updatePhoneLoginTypeUI(tabPhonePassword, tabPhoneCode,
                    layoutPasswordLogin, layoutCodeLogin, layoutRememberPassword,
                    purple500, lightPurple, gray, white)
            }
        }

        // 获取验证码
        btnGetCode.setOnClickListener {
            val phone = etAccount.text.toString().trim()
            if (phone.isEmpty()) {
                Toast.makeText(this, "请输入手机号", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "验证码已发送：666", Toast.LENGTH_SHORT).show()
            }
        }

        // 登录按钮
        btnLogin.setOnClickListener {
            val account = etAccount.text.toString().trim()

            if (account.isEmpty()) {
                val hint = if (loginType == 0) "请输入账号" else "请输入手机号"
                Toast.makeText(this, hint, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            when (loginType) {
                0 -> {
                    // 账号密码登录
                    val password = etPassword.text.toString().trim()
                    if (password.isEmpty()) {
                        Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show()
                    } else {
                        val user = UserManager.loginByUsername(account, password)
                        if (user != null) {
                            handleLoginSuccess(account, password, cbRememberPassword, user)
                        } else {
                            Toast.makeText(this, "账号或密码错误", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                1 -> {
                    // 手机号登录
                    if (phoneLoginType == 0) {
                        // 手机号密码登录
                        val password = etPassword.text.toString().trim()
                        if (password.isEmpty()) {
                            Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show()
                        } else {
                            val user = UserManager.loginByPhone(account, password)
                            if (user != null) {
                                handleLoginSuccess(account, password, cbRememberPassword, user)
                            } else {
                                Toast.makeText(this, "手机号或密码错误", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        // 手机号验证码登录
                        val code = etCode.text.toString().trim()
                        if (code.isEmpty()) {
                            Toast.makeText(this, "请输入验证码", Toast.LENGTH_SHORT).show()
                        } else if (code != CORRECT_CODE) {
                            Toast.makeText(this, "验证码错误", Toast.LENGTH_SHORT).show()
                        } else {
                            val user = UserManager.loginByPhoneCode(account)
                            if (user != null) {
                                handleLoginSuccess(account, "", cbRememberPassword, user)
                            } else {
                                Toast.makeText(this, "该手机号未注册", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }

        tvSignUp.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }
        
        // 长按清除数据（仅用于测试）
        tvSignUp.setOnLongClickListener {
            UserManager.init(this, true) // 重新初始化，清除旧数据并添加测试用户
            Toast.makeText(this, "数据已重置", Toast.LENGTH_SHORT).show()
            true
        }

        tvForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateLoginTypeUI(
        tabAccountLogin: TextView,
        tabPhoneLogin: TextView,
        layoutPhoneSubTabs: LinearLayout,
        layoutPasswordLogin: LinearLayout,
        layoutCodeLogin: LinearLayout,
        layoutRememberPassword: LinearLayout,
        etAccount: EditText,
        purple500: Int,
        lightPurple: Int,
        gray: Int,
        white: Int
    ) {
        if (loginType == 0) {
            // 账号登录
            tabAccountLogin.setTextColor(purple500)
            tabAccountLogin.setBackgroundColor(lightPurple)
            tabPhoneLogin.setTextColor(gray)
            tabPhoneLogin.setBackgroundColor(white)
            layoutPhoneSubTabs.visibility = LinearLayout.GONE
            layoutPasswordLogin.visibility = LinearLayout.VISIBLE
            layoutCodeLogin.visibility = LinearLayout.GONE
            layoutRememberPassword.visibility = LinearLayout.VISIBLE
            etAccount.hint = "请输入账号"
            etAccount.inputType = InputType.TYPE_CLASS_TEXT
        } else {
            // 手机号登录
            tabPhoneLogin.setTextColor(purple500)
            tabPhoneLogin.setBackgroundColor(lightPurple)
            tabAccountLogin.setTextColor(gray)
            tabAccountLogin.setBackgroundColor(white)
            layoutPhoneSubTabs.visibility = LinearLayout.VISIBLE
            updatePhoneLoginTypeUI(
                findViewById(R.id.tabPhonePassword),
                findViewById(R.id.tabPhoneCode),
                layoutPasswordLogin,
                layoutCodeLogin,
                layoutRememberPassword,
                purple500,
                lightPurple,
                gray,
                white
            )
            etAccount.hint = "请输入手机号"
            etAccount.inputType = InputType.TYPE_CLASS_PHONE
        }
    }

    private fun updatePhoneLoginTypeUI(
        tabPhonePassword: TextView,
        tabPhoneCode: TextView,
        layoutPasswordLogin: LinearLayout,
        layoutCodeLogin: LinearLayout,
        layoutRememberPassword: LinearLayout,
        purple500: Int,
        lightPurple: Int,
        gray: Int,
        white: Int
    ) {
        if (phoneLoginType == 0) {
            // 手机号密码登录
            tabPhonePassword.setTextColor(purple500)
            tabPhonePassword.setBackgroundColor(lightPurple)
            tabPhoneCode.setTextColor(gray)
            tabPhoneCode.setBackgroundColor(white)
            layoutPasswordLogin.visibility = LinearLayout.VISIBLE
            layoutCodeLogin.visibility = LinearLayout.GONE
            layoutRememberPassword.visibility = LinearLayout.VISIBLE
        } else {
            // 手机号验证码登录
            tabPhoneCode.setTextColor(purple500)
            tabPhoneCode.setBackgroundColor(lightPurple)
            tabPhonePassword.setTextColor(gray)
            tabPhonePassword.setBackgroundColor(white)
            layoutPasswordLogin.visibility = LinearLayout.GONE
            layoutCodeLogin.visibility = LinearLayout.VISIBLE
            layoutRememberPassword.visibility = LinearLayout.GONE
        }
    }

    private fun handleLoginSuccess(
        account: String,
        password: String,
        cbRememberPassword: CheckBox,
        user: User
    ) {
        // 保存或清除密码
        if (cbRememberPassword.isChecked && password.isNotEmpty()) {
            savePassword(account, password)
        } else {
            clearPassword()
        }
        Toast.makeText(this, "登录成功！", Toast.LENGTH_SHORT).show()
        // 管理员和普通用户都登录到HomeActivity
       val intent = Intent(this, HomeActivity::class.java)
       startActivity(intent)
        finish()
   }

    private fun loadSavedPassword(etAccount: EditText, etPassword: EditText, cbRememberPassword: CheckBox) {
        val rememberPassword = sharedPreferences.getBoolean(KEY_REMEMBER_PASSWORD, false)
        if (rememberPassword) {
            val savedAccount = sharedPreferences.getString(KEY_ACCOUNT, "")
            val savedPassword = sharedPreferences.getString(KEY_PASSWORD, "")
            etAccount.setText(savedAccount)
            etPassword.setText(savedPassword)
            cbRememberPassword.isChecked = true
        }
    }

    private fun savePassword(account: String, password: String) {
        val editor = sharedPreferences.edit()
        editor.putString(KEY_ACCOUNT, account)
        editor.putString(KEY_PASSWORD, password)
        editor.putBoolean(KEY_REMEMBER_PASSWORD, true)
        editor.apply()
    }

    private fun clearPassword() {
        val editor = sharedPreferences.edit()
        editor.remove(KEY_ACCOUNT)
        editor.remove(KEY_PASSWORD)
        editor.putBoolean(KEY_REMEMBER_PASSWORD, false)
        editor.apply()
    }
}
