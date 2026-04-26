package org.freedu.chattingapplicationaib7.view.chat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.freedu.chattingapplicationaib7.databinding.ActivityCreateGroupDialogBinding

class CreateGroupDialog : AppCompatActivity() {


    private lateinit var binding: ActivityCreateGroupDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCreateGroupDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)


    }

}