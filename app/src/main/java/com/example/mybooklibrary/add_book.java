package com.example.mybooklibrary;

import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;

public class add_book extends Fragment {


    EditText etBookTitle,etAuthorName,etPublishedYear,etDescription;
    Spinner spCategory;
    Button btnSaveBook;
    LinearLayout coverImageContainer;
    ImageView ivBookCover;
    TextView tvSelectCover;

    Uri coverImageUri = null;

    ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            coverImageUri = uri;
                            ivBookCover.setImageURI(uri);
                            tvSelectCover.setVisibility(View.GONE);
                        }
                    }
            );




    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View myView= inflater.inflate(R.layout.fragment_add_book, container, false);

        etBookTitle=myView.findViewById(R.id.etBookTitle);
        etAuthorName=myView.findViewById(R.id.etAuthorName);
        etPublishedYear=myView.findViewById(R.id.etPublishedYear);
        etDescription=myView.findViewById(R.id.etDescription);
        spCategory=myView.findViewById(R.id.spCategory);
        btnSaveBook=myView.findViewById(R.id.btnSaveBook);
        coverImageContainer=myView.findViewById(R.id.coverImageContainer);
        ivBookCover=myView.findViewById(R.id.ivBookCover);
        tvSelectCover=myView.findViewById(R.id.tvSelectCover);

        coverImageContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imagePicker.launch("image/*");
            }
        });




        String[] category={
                "Fiction",
                "Non-Fiction",
                "Science",
                "Technology",
                "History",
                "Biography",
                "Business",
                "Education",
                "Religion",
                "Self-Help",
                "Others"
        };

        ArrayAdapter<String> adapter=new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item,category
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);


        btnSaveBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String BookTitle=etBookTitle.getText().toString();
                String AuthorName=etAuthorName.getText().toString();

                String SPublishedYear=etPublishedYear.getText().toString().trim();

                int PublishedYear=0;

                if (!SPublishedYear.isEmpty()){
                    PublishedYear=Integer.parseInt(SPublishedYear);
                }


                String Description=etDescription.getText().toString();
                String categoryName= spCategory.getSelectedItem().toString();


                Bitmap bitmap = null;

                if (coverImageUri != null) {
                    try {
                        if (Build.VERSION.SDK_INT >= 28) {

                            bitmap = ImageDecoder.decodeBitmap(
                                    ImageDecoder.createSource(
                                            requireContext().getContentResolver(),
                                            coverImageUri
                                    )
                            );

                        } else {
                            bitmap = MediaStore.Images.Media.getBitmap(
                                    requireContext().getContentResolver(),
                                    coverImageUri
                            );
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                byte[] imageBytes = null;

                if (bitmap != null) {
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();

                    bitmap.compress(
                            Bitmap.CompressFormat.JPEG,
                            80,
                            stream
                    );

                    imageBytes = stream.toByteArray();
                }


                if (BookTitle.length()>0 &&  AuthorName.length() > 0 &&
                        categoryName.length() > 0 ){


                    MSQLitedatabase msqLitedatabase=new MSQLitedatabase(getContext());
                    msqLitedatabase.insertBook(BookTitle,AuthorName,categoryName,PublishedYear,Description,imageBytes);

                    Toast.makeText(requireContext(),"Book added successfully",Toast.LENGTH_SHORT).show();
                    etBookTitle.setText("");
                    etAuthorName.setText("");
                    if (SPublishedYear != null){
                        etPublishedYear.setText("");
                    }


                    if (Description!=null){
                        etDescription.setText("");
                    }



                }else {
                    Toast.makeText(requireContext(),
                            "Please fill in Book Title and Author Name",
                            Toast.LENGTH_SHORT).show();
                }





            }
        });






        


        return myView;
    }





}