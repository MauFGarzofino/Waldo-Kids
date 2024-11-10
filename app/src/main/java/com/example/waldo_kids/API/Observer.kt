package com.example.waldo_kids.API

import android.app.Activity
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.waldo_kids.Classes.NestToken
import com.example.waldo_kids.Classes.ParentAdapter
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.concurrent.TimeUnit

class Observer() {
        val nestToken : NestToken = NestToken.instance
        private var firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
        private lateinit var parentAdapter : ParentAdapter
        private lateinit var recyclerView: RecyclerView

        fun observeData(apiService: ApiService, activity: Activity) : Disposable{
            val recyclerView = activity.findViewById<RecyclerView>(R.id.recycleParents)
            val token = nestToken.getToken(activity)
            if (token == null) {
                Log.e("AuthError", "No se encontró el token JWT en SharedPreferences")
            }

            val observable = Observable.interval(0,10, TimeUnit.SECONDS)
                .flatMap { apiService.getAllParentsByIDKid(firebaseAuth.currentUser?.uid.toString(),"Bearer $token")}
                .distinctUntilChanged()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())

            val disposable = observable.subscribe ({
                    dataList -> parentAdapter = ParentAdapter(dataList)
                    recyclerView.adapter = parentAdapter
               }, {
                   error ->
                    Toast.makeText(activity, "Error en cargar los padres", Toast.LENGTH_SHORT).show()
                })
            return disposable
        }
}