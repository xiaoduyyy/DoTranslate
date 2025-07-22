package com.example.dotranslate.personal.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.adapter.SettingAdapter
import com.example.dotranslate.databinding.ActivitySettingBinding
import com.example.dotranslate.databinding.ItemSettingDetailBinding
import com.example.dotranslate.personal.viewmodel.SettingViewModel
import java.io.File
import java.io.FileOutputStream

class SettingActivity : AppCompatActivity() {


    private lateinit var adapter: SettingAdapter
    private val binding by lazy {
        ActivitySettingBinding.inflate(layoutInflater)
    }
    private val viewModel: SettingViewModel by viewModels()
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = saveImageToInternalStorage(this, it)
            if (savedPath != null) {
                val file = File(savedPath)
                val uri = Uri.fromFile(file)
                val uriWithTag = Uri.parse(
                    uri.toString() + "?t" +
                            "=" + System.currentTimeMillis()
                )
                binding.ivSettingPerson.setImageURI(uriWithTag)
                val sharedPref = getSharedPreferences("user_profile", Context.MODE_PRIVATE)
                sharedPref.edit().putString("avatar_path", savedPath).apply()

            }
        }
    }

    override fun onResume() {
        super.onResume()
        val sharedPref = getSharedPreferences("user_profile", Context.MODE_PRIVATE)
        val savedPath = sharedPref.getString("avatar_path", null)
        savedPath?.let {
            binding.ivSettingPerson.setImageURI(Uri.fromFile(File(it)))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.settingMain) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        this.enableEdgeToEdge()
        initView()
        initListener()
    }

    fun initView() {
        adapter = SettingAdapter(viewModel.getSettingList())
        binding.rvSetting.adapter = adapter
        binding.rvSetting.layoutManager = LinearLayoutManager(this)
    }

    fun initListener() {
        adapter.setOnItemClickListener(object : SettingAdapter.OnItemClickListener {
            override fun onClick(item: String) {
                when (item) {
                    "昵称" -> {
                        showRenameDialog()
                    }

                    "性别" -> {
                        showGenderDialog()
                    }

                    "简介" -> {
                        showIntroDialog()
                    }
                }
            }
        })
        binding.ivSettingPerson.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    private fun showGenderDialog() {
        val genderOptions = arrayOf("男", "女", "未知")
        var selected = -1

        AlertDialog.Builder(this)
            .setTitle("请选择性别")
            .setSingleChoiceItems(genderOptions, selected) { dialog, which ->
                selected = which
            }
            .setPositiveButton("确定") { dialog, _ ->
                if (selected != -1) {
                    val chosenGender = genderOptions[selected]
                    val sp = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    sp.edit().putString("gender", chosenGender).apply()
                }
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    fun showRenameDialog() {
        val currentName = getSharedPreferences("user_prefs", MODE_PRIVATE)
            .getString("user_name", "") ?: ""
        val editText = EditText(this)
        editText.setText(currentName)
        editText.setSelection(currentName.length)

        AlertDialog.Builder(this)
            .setTitle("修改名称")
            .setView(editText)
            .setPositiveButton("确定") { dialog, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty()) {
                    val sp = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    sp.edit().putString("user_name", newName).apply()
                }
                dialog.dismiss()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    fun showIntroDialog() {
        val currentIntro = getSharedPreferences("user_prefs", MODE_PRIVATE)
            .getString("user_intro", "") ?: ""
        val editText = EditText(this)
        editText.setText(currentIntro)
        editText.setSelection(currentIntro.length)

        AlertDialog.Builder(this)
            .setTitle("修改简介")
            .setView(editText)
            .setPositiveButton("确定") { dialog, _ ->
                val newIntro = editText.text.toString().trim()
                if (newIntro.isNotEmpty()) {
                    val sp = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    sp.edit().putString("user_intro", newIntro).apply()
                }
                dialog.dismiss()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }



    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            val file = File(context.filesDir, "avatar.jpg") // app私有目录
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            outputStream.flush()
            outputStream.close()

            file.absolutePath // 返回保存路径
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


}