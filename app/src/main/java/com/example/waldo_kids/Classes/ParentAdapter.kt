package com.example.waldo_kids.Classes

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.waldo_kids.Models.EnrollmentParent
import com.example.waldo_kids.R
import com.squareup.picasso.Picasso

class ParentAdapter(private val parentList : List<EnrollmentParent>, private val context: Context) :
    RecyclerView.Adapter<ParentAdapter.ParenViewHolder>() {

    inner class ParenViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val photo : ImageView = itemView.findViewById(R.id.imagePhoto)
        val familyName: TextView = itemView.findViewById(R.id.ParentName)
        val email: TextView = itemView.findViewById(R.id.ParentDirection)
        val phone: TextView = itemView.findViewById(R.id.ParentPhone)
        val buttonCall: Button = itemView.findViewById(R.id.buttonCallParent)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParenViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.parent_cart, parent, false)
        return ParenViewHolder(view)
    }

    override fun getItemCount(): Int {
        return parentList.size
    }
    override fun onBindViewHolder(holder: ParenViewHolder, position: Int) {
        val item = parentList[position]
        holder.familyName.text = item.familyName
        holder.email.text = item.email
        holder.phone.text = if (item.phone == "null" || item.phone.isNullOrBlank()) "911" else item.phone
        Picasso.get()
            .load(item.photo)
            .placeholder(R.drawable.defaults)
            .error(R.drawable.error)
            .into(holder.photo)

        holder.buttonCall.setOnClickListener {
            val phoneNumber = holder.phone.text.toString()
            Log.e("Calling", "Attempting to call number $phoneNumber")
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
            }
            context.startActivity(intent)
        }
    }
}