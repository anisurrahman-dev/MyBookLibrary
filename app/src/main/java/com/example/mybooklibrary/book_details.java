package com.example.mybooklibrary;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class book_details extends AppCompatActivity {

    ImageView ivDetailsCover;
    TextView tvDetailsTitle,tvDetailsAuthor,tvDetailsCategory,tvDetailsYear,tvDetailsStatus,tvDetailsDescription,tvDetailsDate,tvDetailsFavorite;

    public static String DetailsTitle="";
    public static String DetailsAuthor="";
    public static String DetailsCategory="";
    public static String DetailsYear="";
    public static String DetailsDescription="";
    public static String DetailsStatus="";
    public static String DetailsDate="";
    public static String DetailsFavorite="";

    public static Bitmap DetailsCover=null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ivDetailsCover=findViewById(R.id.ivDetailsCover);
        tvDetailsTitle=findViewById(R.id.tvDetailsTitle);
        tvDetailsAuthor=findViewById(R.id.tvDetailsAuthor);
        tvDetailsCategory=findViewById(R.id.tvDetailsCategory);
        tvDetailsYear=findViewById(R.id.tvDetailsYear);
        tvDetailsDescription=findViewById(R.id.tvDetailsDescription);
        tvDetailsStatus=findViewById(R.id.tvDetailsStatus);
        tvDetailsDate=findViewById(R.id.tvDetailsDate);
        tvDetailsFavorite=findViewById(R.id.tvDetailsFavorite);

        if (DetailsCover!=null){
            ivDetailsCover.setImageBitmap(DetailsCover);
        }

        tvDetailsTitle.setText(DetailsTitle);
        tvDetailsAuthor.setText(DetailsAuthor);
        tvDetailsCategory.setText(DetailsCategory);
        tvDetailsYear.setText(DetailsYear);
        tvDetailsDescription.setText(DetailsDescription);
        tvDetailsStatus.setText(DetailsStatus);
        tvDetailsDate.setText(DetailsDate);
        tvDetailsFavorite.setText(DetailsFavorite);



    }
}