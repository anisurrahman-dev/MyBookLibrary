package com.example.mybooklibrary;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;


public class home extends Fragment {

    EditText searchBooks;
    TextView totalBooks,readBooks,unreadBooks;

    RecyclerView recentBooksRecyclerView;

    HashMap<String,String> hashMap;
    ArrayList<HashMap<String,String>> arrayList=new ArrayList<>();


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View myView= inflater.inflate(R.layout.fragment_home, container, false);

        searchBooks=myView.findViewById(R.id.searchBooks);
        totalBooks=myView.findViewById(R.id.totalBooks);
        readBooks=myView.findViewById(R.id.readBooks);
        unreadBooks=myView.findViewById(R.id.unreadBooks);

        recentBooksRecyclerView=myView.findViewById(R.id.recentBooksRecyclerView);


        MSQLitedatabase msqLitedatabase=new MSQLitedatabase(getContext());

        searchBooks.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {


            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                String title = s.toString().trim();

                if (title.isEmpty()) {
                    searchdataload(msqLitedatabase.recentallBooks());
                } else {
                    searchdataload(msqLitedatabase.searchbooks(title));
                }

            }
        });


        loadDate();

        Myadepter myadepter=new Myadepter();
        recentBooksRecyclerView.setAdapter(myadepter);
        recentBooksRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));



        return myView;
    }


    //========================================================================
    //========================================================================

    private void loadDate(){



        MSQLitedatabase msqLitedatabase=new MSQLitedatabase(getContext());

        Cursor countCursor = msqLitedatabase.getBooks();
        totalBooks.setText(String.valueOf(countCursor.getCount()));
        countCursor.close();

        Cursor cursor = msqLitedatabase.recentallBooks();

        while (cursor.moveToNext()){

            int id=cursor.getInt(0);
            String title=cursor.getString(1);
            String author=cursor.getString(2);
            String category=cursor.getString(3);
            int published_year=cursor.getInt(4);
            String description=cursor.getString(5);
            byte[] cover_image=cursor.getBlob(6);
            int is_read=cursor.getInt(7);
            int is_favorite=cursor.getInt(8);
            int date_added=cursor.getInt(9);

            hashMap=new HashMap<>();
            hashMap.put("id",String.valueOf(id));
            hashMap.put("title",title);
            hashMap.put("author",author);
            hashMap.put("category",category);
            hashMap.put("published_year",String.valueOf(published_year));
            hashMap.put("description",description);

            String imageString="";
            if (cover_image!=null){
                imageString= Base64.encodeToString(cover_image,Base64.DEFAULT);
            }

            hashMap.put("cover_image",imageString);
            hashMap.put("is_read",String.valueOf(is_read));
            hashMap.put("is_favorite",String.valueOf(is_favorite));
            hashMap.put("date_added",String.valueOf(date_added));

            arrayList.add(hashMap);

        }


    }



    //========================================================================


    //========================================================

    private class Myadepter extends RecyclerView.Adapter<Myadepter.MyViewHolder>{

        private class MyViewHolder extends RecyclerView.ViewHolder{

            ImageView ivBookCover,ivBookMenu;
            TextView tvBookTitle,tvBookAuthor,tvBookCategory,tvReadingStatus;


            public MyViewHolder(@NonNull View itemView) {
                super(itemView);

                tvBookTitle=itemView.findViewById(R.id.tvBookTitle);
                tvBookAuthor=itemView.findViewById(R.id.tvBookAuthor);
                tvBookCategory=itemView.findViewById(R.id.tvBookCategory);
                tvReadingStatus=itemView.findViewById(R.id.tvReadingStatus);
                ivBookCover=itemView.findViewById(R.id.ivBookCover);
                ivBookMenu=itemView.findViewById(R.id.ivBookMenu);


            }
        }


        @NonNull
        @Override
        public Myadepter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater=getLayoutInflater();
            View myView=layoutInflater.inflate(R.layout.item_library,parent,false);

            return new Myadepter.MyViewHolder(myView);
        }

        @Override
        public void onBindViewHolder(@NonNull Myadepter.MyViewHolder holder, int position) {

            hashMap=arrayList.get(position);

            String id=hashMap.get("id");
            String title=hashMap.get("title");
            String author=hashMap.get("author");
            String category=hashMap.get("category");
            String published_year=hashMap.get("published_year");
            String description=hashMap.get("description");
            String cover_image=hashMap.get("cover_image");
            String is_read=hashMap.get("is_read");
            String is_favorite=hashMap.get("is_favorite");
            String date_added=hashMap.get("date_added");

            holder.tvBookTitle.setText(title);
            holder.tvBookAuthor.setText(author);
            holder.tvBookCategory.setText(category);
            //  holder.tvReadingStatus.setText(is_read);


            if (cover_image!=null && !cover_image.isEmpty()){

                byte[] imageBytes= Base64.decode(cover_image,Base64.DEFAULT);

                Bitmap bitmap= BitmapFactory.decodeByteArray(imageBytes,0,imageBytes.length);


                holder.ivBookCover.setImageBitmap(bitmap);

            }










        }

        @Override
        public int getItemCount() {
            return arrayList.size();
        }




    }
//========================================================================


    @Override
    public void onResume() {
        super.onResume();
        arrayList.clear();
        loadDate();
        recentBooksRecyclerView.getAdapter().notifyDataSetChanged();
    }

    //=======================================================

    private void searchdataload(Cursor cursor){

      //  MSQLitedatabase msqLitedatabase=new MSQLitedatabase(getContext());

       // Cursor cursor= msqLitedatabase.getBooks();

        arrayList.clear();

        while (cursor.moveToNext()){

            int id=cursor.getInt(0);
            String title=cursor.getString(1);
            String author=cursor.getString(2);
            String category=cursor.getString(3);
            int published_year=cursor.getInt(4);
            String description=cursor.getString(5);
            byte[] cover_image=cursor.getBlob(6);
            int is_read=cursor.getInt(7);
            int is_favorite=cursor.getInt(8);
            int date_added=cursor.getInt(9);

            hashMap=new HashMap<>();
            hashMap.put("id",String.valueOf(id));
            hashMap.put("title",title);
            hashMap.put("author",author);
            hashMap.put("category",category);
            hashMap.put("published_year",String.valueOf(published_year));
            hashMap.put("description",description);

            String imageString="";
            if (cover_image!=null){
                imageString= Base64.encodeToString(cover_image,Base64.DEFAULT);
            }

            hashMap.put("cover_image",imageString);
            hashMap.put("is_read",String.valueOf(is_read));
            hashMap.put("is_favorite",String.valueOf(is_favorite));
            hashMap.put("date_added",String.valueOf(date_added));

            arrayList.add(hashMap);

        }

        Myadepter myadepter=new Myadepter();
        recentBooksRecyclerView.setAdapter(myadepter);
        recentBooksRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));


    }



//==============================================


}