package com.example.waldo_kids.Classes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.waldo_kids.Models.EnrollmentParent
import com.example.waldo_kids.R

class ParentAdapter(private val parentList : List<EnrollmentParent>) :
    RecyclerView.Adapter<ParentAdapter.ParenViewHolder>() {

    inner class ParenViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val familyName: TextView = itemView.findViewById(R.id.ParentName)
        val email: TextView = itemView.findViewById(R.id.ParentDirection)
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
    }
}