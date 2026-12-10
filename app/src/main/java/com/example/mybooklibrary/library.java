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


public class library extends Fragment {

    TextView catAllBooks,catFiction,catScience,catHistory,catTechnology,catBiography,tvBookCount,catOthers,catSelfHelf,catReligion,catEducation,catBusiness,catNonFiction;
    RecyclerView rvBooks;
    EditText etSearchBooks;
    String selectedCategory="All";
    HashMap<String,String> hashMap;
    ArrayList<HashMap<String,String>> arrayList=new ArrayList<>();

    Myadepter myadepter;
    public boolean favoriteOnly=false;




    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View myView= inflater.inflate(R.layout.fragment_library, container, false);

        catAllBooks=myView.findViewById(R.id.catAllBooks);
        catFiction=myView.findViewById(R.id.catFiction);
        catScience=myView.findViewById(R.id.catScience);
        catHistory=myView.findViewById(R.id.catHistory);
        catTechnology=myView.findViewById(R.id.catTechnology);
        catBiography=myView.findViewById(R.id.catBiography);
        catOthers=myView.findViewById(R.id.catOthers);
        catSelfHelf=myView.findViewById(R.id.catSelfHelf);
        catReligion=myView.findViewById(R.id.catReligion);
        catEducation=myView.findViewById(R.id.catEducation);
        catBusiness=myView.findViewById(R.id.catBusiness);
        catNonFiction=myView.findViewById(R.id.catNonFiction);

        tvBookCount=myView.findViewById(R.id.tvBookCount);
        rvBooks=myView.findViewById(R.id.rvBooks);
        etSearchBooks=myView.findViewById(R.id.etSearchBooks);

        myadepter = new Myadepter();

        rvBooks.setLayoutManager(new LinearLayoutManager(getContext()));
        rvBooks.setAdapter(myadepter);

        loadDate();


        catAllBooks.setOnClickListener(v -> filterBooks("All"));
        catFiction.setOnClickListener(v -> filterBooks("Fiction"));
        catScience.setOnClickListener(v -> filterBooks("Science"));
        catHistory.setOnClickListener(v -> filterBooks("History"));
        catTechnology.setOnClickListener(v -> filterBooks("Technology"));
        catBiography.setOnClickListener(v -> filterBooks("Biography"));
        catOthers.setOnClickListener(v -> filterBooks("Others"));
        catSelfHelf.setOnClickListener(v -> filterBooks("Self-Help"));
        catReligion.setOnClickListener(v -> filterBooks("Religion"));
        catEducation.setOnClickListener(v -> filterBooks("Education"));
        catBusiness.setOnClickListener(v -> filterBooks("Business"));
        catNonFiction.setOnClickListener(v -> filterBooks("Non-Fiction"));


        etSearchBooks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadDate();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return myView;
    }

    //========================================================================
    //========================================================================

    private void loadDate(){

       arrayList.clear();



        MSQLitedatabase msqLitedatabase=new MSQLitedatabase(getContext());
        Cursor cursor= msqLitedatabase.getBooks();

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

            if (favoriteOnly && is_favorite !=1){
                continue;
            }

            int date_added=cursor.getInt(9);

            String search = etSearchBooks.getText().toString().trim();

            if ((!selectedCategory.equals("All") &&
                    !category.equalsIgnoreCase(selectedCategory))
                    || !title.toLowerCase().contains(search.toLowerCase())) {
                continue;
            }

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

            if (!selectedCategory.equals("All") &&
                    !category.equalsIgnoreCase(selectedCategory)) {
                continue;
            }

            arrayList.add(hashMap);

        }

        cursor.close();
        tvBookCount.setText(String.valueOf("Total Books: "+arrayList.size()));
        myadepter.notifyDataSetChanged();


    }

    //========================================================================

    private void filterBooks(String category) {

        selectedCategory = category;
        loadDate();

    }


    //========================================================================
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
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater=getLayoutInflater();
            View myView=layoutInflater.inflate(R.layout.item_library,parent,false);

            return new MyViewHolder(myView);
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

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

                byte[] imageBytes=Base64.decode(cover_image,Base64.DEFAULT);

                Bitmap bitmap= BitmapFactory.decodeByteArray(imageBytes,0,imageBytes.length);


                holder.ivBookCover.setImageBitmap(bitmap);

            }


            holder.ivBookMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String[] options;

                    if (is_favorite.equals("1")) {
                        options = new String[]{"Remove from Favorites", "Delete"};
                    } else {
                        options = new String[]{"Add to Favorites", "Delete"};
                    }

                    new AlertDialog.Builder(getContext())
                            .setTitle("Book Options")
                            .setItems(options, (dialog, which) -> {

                                if (which == 0) {

                                    int newFavorite = is_favorite.equals("1") ? 0 : 1;

                                    MSQLitedatabase database =
                                            new MSQLitedatabase(getContext());

                                    database.updateFavorite(id, newFavorite);

                                    loadDate();

                                } else if (which == 1) {

                                    new AlertDialog.Builder(getContext())
                                            .setTitle("Delete Book")
                                            .setMessage("Are you sure you want to delete this book?")
                                            .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                                            .setPositiveButton("Delete", (d, w) -> {

                                                MSQLitedatabase database =
                                                        new MSQLitedatabase(getContext());

                                                database.deleteById(id);

                                                loadDate();

                                            })
                                            .show();
                                }

                            })
                            .show();
                }
            });



            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    startActivity(new Intent(getContext(), book_details.class));

                    Bitmap bitmap=((BitmapDrawable)holder.ivBookCover.getDrawable()).getBitmap();
                    book_details.DetailsCover=bitmap;

                    book_details.DetailsTitle="Book Name: "+title;
                    book_details.DetailsAuthor="Author: "+author;
                    book_details.DetailsCategory="Category: "+category;
                    book_details.DetailsYear="Published year: "+published_year;
                    book_details.DetailsDescription=description;
                  //  book_details.DetailsStatus=description;
                    String dateTime=new SimpleDateFormat("dd MMM yyyy , hh:mm a", Locale.getDefault()).format(new Date(Long.parseLong(date_added)));
                    book_details.DetailsDate=dateTime     ;
                   // book_details.DetailsFavorite=;




                }
            });



        }

        @Override
        public int getItemCount() {
            return arrayList.size();
        }




    }

    //============================================================





//==============================================

//========================================================================




    @Override
    public void onResume() {
        super.onResume();
      if (myadepter != null){
          loadDate();
      }
    }


    //========================================================================
    //========================================================================
}