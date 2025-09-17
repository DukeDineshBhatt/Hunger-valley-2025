package my.dinesh.hungervalley;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class MainActivity extends BaseActivity {


    public static final String PREFS_NAME = "MyPrefsFile";
    private static final String SELECTED_ITEM = "arg_selected_item";
    Window window;
    int flags;
    FloatingActionButton call_fab;
    int mSelectedItem;
    EditText searchView;

    ArrayList<LinkDataModel> list;


    private RecyclerView recyclerView;
    ProgressBar progressBar;
    private DatabaseReference mCartDatabase;
    String uId;

    String rName, call_number;

    myAdapter adapter;
    mainAdapter adapter1;
    LinkAdapter linkadapter;

    List<String> mSliderItems;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        flags = getWindow().getDecorView().getSystemUiVisibility(); // get current flag
        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
        getWindow().getDecorView().setSystemUiVisibility(flags);
        getWindow().setStatusBarColor(Color.WHITE);

        SharedPreferences settings = getSharedPreferences(MainActivity.PREFS_NAME, 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putBoolean("hasLoggedIn", true);
        editor.apply();

        call_fab = findViewById(R.id.call_fab);


        SharedPreferences shared = getSharedPreferences("myAppPrefs", MODE_PRIVATE);
        uId = (shared.getString("user_id", ""));

        window = getWindow();
        FirebaseApp.initializeApp(this);

        list = new ArrayList<>();



        recyclerView = findViewById(R.id.upload_list);
        searchView = findViewById(R.id.searchView);
        RecyclerView cat = findViewById(R.id.cat);
        RecyclerView link_recycler = findViewById(R.id.link_recycler);
        progressBar = findViewById(R.id.progressBar);

        mSliderItems = new ArrayList<>();

        FirebaseApp.initializeApp(this);

        DatabaseReference mRestaurantDatabase = FirebaseDatabase.getInstance().getReference().child("Restaurants");
        mRestaurantDatabase.keepSynced(true);

        DatabaseReference mPhoneNumberDatabase = FirebaseDatabase.getInstance().getReference().child("Admin");
        mPhoneNumberDatabase.keepSynced(true);

        mRestaurantDatabase = FirebaseDatabase.getInstance().getReference().child("Restaurants");
        mRestaurantDatabase.keepSynced(true);

        DatabaseReference mGroceryDatabase = FirebaseDatabase.getInstance().getReference().child("Groceries").child("Categories");
        mGroceryDatabase.keepSynced(true);

        mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View");

        DatabaseReference mImageDatabase = FirebaseDatabase.getInstance().getReference().child("Main Images");
        mImageDatabase.keepSynced(true);

        DatabaseReference mLinkDatabase = FirebaseDatabase.getInstance().getReference().child("Main Images").child("Link Images");
        mLinkDatabase.keepSynced(true);

        DatabaseReference mMainBannerDatabase = FirebaseDatabase.getInstance().getReference().child("Main Banner");
        mMainBannerDatabase.keepSynced(true);

        progressBar.setVisibility(View.VISIBLE);

        mPhoneNumberDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                call_number = Objects.requireNonNull(dataSnapshot.child("Phone_number").getValue()).toString();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        call_fab.setOnClickListener(view -> {

            Intent i = new Intent(Intent.ACTION_DIAL);
            String p = "tel:" + call_number;
            i.setData(Uri.parse(p));
            startActivity(i);

        });

        LinearLayoutManager linearLayoutManager = new

                LinearLayoutManager(MainActivity.this);
        recyclerView.setLayoutManager(linearLayoutManager);


        cat.setLayoutManager(new GridLayoutManager(this, 4));

        link_recycler.setLayoutManager(new

                LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));


        if (isNetworkConnectionAvailable()) {

            progressBar.setVisibility(View.VISIBLE);

            FirebaseRecyclerOptions<CatSetGet> options =
                    new FirebaseRecyclerOptions.Builder<CatSetGet>()
                            .setQuery(FirebaseDatabase.getInstance().getReference().child("Categories"), CatSetGet.class)
                            .build();


            adapter = new myAdapter(options);
            cat.setAdapter(adapter);


            FirebaseRecyclerOptions<MyDataSetGet> options1 =
                    new FirebaseRecyclerOptions.Builder<MyDataSetGet>()
                            .setQuery(FirebaseDatabase.getInstance().getReference().child("Restaurants"), MyDataSetGet.class)
                            .build();

            adapter1 = new mainAdapter(options1);
            recyclerView.setNestedScrollingEnabled(false);
            recyclerView.setAdapter(adapter1);

            FirebaseRecyclerOptions<LinkDataModel> options2 =
                    new FirebaseRecyclerOptions.Builder<LinkDataModel>()
                            .setQuery(FirebaseDatabase.getInstance().getReference().child("Main Images").child("Link Images"), LinkDataModel.class)
                            .build();

            linkadapter = new LinkAdapter(options2);
            link_recycler.setNestedScrollingEnabled(false);
            link_recycler.setAdapter(linkadapter);


            searchView.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {


                }

                @Override
                public void afterTextChanged(Editable editable) {

                    processSearch(editable.toString());
                }
            });


        }

        progressBar.setVisibility(View.GONE);
    }

    private void processSearch(String s) {
        FirebaseRecyclerOptions<MyDataSetGet> options1 =
                new FirebaseRecyclerOptions.Builder<MyDataSetGet>()
                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Restaurants").orderByChild("LowerCase_Restaurant_name").startAt(s.toLowerCase()).endAt(s.toLowerCase() + "\uf8ff"), MyDataSetGet.class)
                        .build();

        adapter1 = new mainAdapter(options1);
        adapter1.startListening();
        recyclerView.setAdapter(adapter1);


    }



    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onStart() {
        super.onStart();
        adapter.startListening();
        adapter1.startListening();
        linkadapter.startListening();
    }

    public class myAdapter extends FirebaseRecyclerAdapter<CatSetGet, myAdapter.myviewholder> {
        public myAdapter(@NonNull FirebaseRecyclerOptions<CatSetGet> options) {
            super(options);
        }

        @Override
        protected void onBindViewHolder(@NonNull myviewholder holder, @SuppressLint("RecyclerView") int position, @NonNull CatSetGet model) {

            holder.name.setText(model.getName());

            Glide.with(holder.img.getContext())
                    .load(model.getImage())
                    .placeholder(R.drawable.placeholder_restaurant)
                    .circleCrop()
                    .into(holder.img);


            holder.itemView.setOnClickListener(v -> {

                Intent intent = new Intent(MainActivity.this, SubCategory.class);
                intent.putExtra("pos", position);
                intent.putExtra("cat_id", model.getName());
                intent.putExtra("image", model.getImage());
                startActivity(intent);


            });

        }

        @NonNull
        @Override
        public myviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.category_list_model2, parent, false);
            return new myviewholder(view);
        }

        class myviewholder extends RecyclerView.ViewHolder {

            ImageView img;
            TextView name;

            public myviewholder(@NonNull View itemView) {
                super(itemView);

                name = itemView.findViewById(R.id.textView18);
                img =  itemView.findViewById(R.id.imageView5);

            }
        }
    }


    public class LinkAdapter extends FirebaseRecyclerAdapter<LinkDataModel, LinkAdapter.myviewholder> {
        public LinkAdapter(@NonNull FirebaseRecyclerOptions<LinkDataModel> options) {
            super(options);
        }

        @Override
        protected void onBindViewHolder(@NonNull myviewholder holder, int position, @NonNull LinkDataModel model) {

            Glide.with(holder.img.getContext()).
                    load(model.getImage())
                    .fitCenter()
                    .apply(RequestOptions.bitmapTransform(new RoundedCorners(38)))
                    .into(holder.img);


            holder.itemView.setOnClickListener(view -> {

                if (!model.getLink().equals("null")) {

                    Intent intent = new Intent();
                    intent.setAction(Intent.ACTION_VIEW);
                    intent.addCategory(Intent.CATEGORY_BROWSABLE);
                    intent.setData(Uri.parse(model.getLink()));
                    startActivity(intent);

                }


            });


        }

        @NonNull
        @Override
        public myviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.link_layout_model, parent, false);
            return new myviewholder(view);
        }

        class myviewholder extends RecyclerView.ViewHolder {

            ImageView img;

            public myviewholder(@NonNull View itemView) {
                super(itemView);
                img =  itemView.findViewById(R.id.image);

            }
        }
    }


    public class mainAdapter extends FirebaseRecyclerAdapter<MyDataSetGet, mainAdapter.myviewholder> {

        public mainAdapter(@NonNull FirebaseRecyclerOptions<MyDataSetGet> options1) {
            super(options1);
        }

        @Override
        protected void onBindViewHolder(@NonNull mainAdapter.myviewholder holder, int position, @NonNull MyDataSetGet model) {

            holder.name.setText(model.getRestaurant_name());
            holder.type.setText(model.getRestaurant_type());


            rName = model.getRestaurant_name();
            final String rating = Double.toString(model.getRating());
            final String discount = Integer.toString(model.getDiscount());

            DecimalFormat df = new DecimalFormat("0.0");

            holder.rating.setText(df.format(model.getRating()));

            Glide.with(holder.image.getContext()).
                    load(model.getBanner())
                    .placeholder(R.drawable.placeholder_restaurant)
                    .apply(RequestOptions.bitmapTransform(new RoundedCorners(22)))
                    .apply(new RequestOptions().override(600))
                    .into(holder.image);


            if (model.getStatus() != null) {

                holder.main_view.setAlpha(0.6f);

            }

            int b = Integer.parseInt(discount);
            if (b > 0) {

                holder.layout_discount.setVisibility(View.VISIBLE);


            } else {

                holder.layout_discount.setVisibility(View.GONE);
            }

            float a = Float.parseFloat(rating);

            if (a > 4.0) {

                holder.layout_rating.setBackgroundResource(R.drawable.star_bg);
            } else if (a > 3.0) {

                holder.layout_rating.setBackgroundResource(R.drawable.star_bg_two);
            } else {

                holder.layout_rating.setBackgroundResource(R.drawable.star_bg_three);
            }

            holder.mView.setOnClickListener(v -> mCartDatabase.child(uId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                    if (dataSnapshot.hasChildren()) {

                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Replace cart items?")
                                .setMessage("Your cart have some items. Do you want to discard and change the restaurant?")
                                .setNegativeButton(android.R.string.no, null)
                                .setPositiveButton(android.R.string.yes, (arg0, arg1) -> {
                                    MainActivity.super.onBackPressed();

                                    mCartDatabase.child(uId).removeValue();

                                    Intent chatIntent = new Intent(MainActivity.this, SingleRestaurant.class);
                                    chatIntent.putExtra("restauranr_id", model.Restaurant_name);
                                    startActivity(chatIntent);
                                }).create().show();


                    } else {

                        Intent chatIntent = new Intent(MainActivity.this, SingleRestaurant.class);
                        chatIntent.putExtra("restauranr_id", model.Restaurant_name);
                        startActivity(chatIntent);


                    }

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            }));


        }

        @NonNull
        @Override
        public mainAdapter.myviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_single, parent, false);
            return new mainAdapter.myviewholder(view);
        }

        class myviewholder extends RecyclerView.ViewHolder {
            View mView;
            LinearLayout layout_discount, layout_rating;
            TextView rating, status, name, type;
            LinearLayout main_view;
            ImageView image;

            public myviewholder(@NonNull View itemView) {
                super(itemView);

                layout_discount = itemView.findViewById(R.id.layout_discount);
                layout_rating =  itemView.findViewById(R.id.layout_rating);
                rating =  itemView.findViewById(R.id.rating);
                name = itemView.findViewById(R.id.name);
                type =  itemView.findViewById(R.id.type);
                main_view = itemView.findViewById(R.id.main_view);
                status = itemView.findViewById(R.id.status);
                image = itemView.findViewById(R.id.image);

                mView = itemView;

            }

        }
    }

    @Override
    int getContentViewId() {
        return R.layout.activity_main;
    }

    @Override
    int getNavigationMenuItemId() {
        return R.id.restaurant;
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(SELECTED_ITEM, mSelectedItem);
        super.onSaveInstanceState(outState);
    }

    public boolean isNetworkConnectionAvailable() {
        ConnectivityManager cm =
                (ConnectivityManager) MainActivity.this.getSystemService(CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null &&
                activeNetwork.isConnected();
        if (isConnected) {
            Log.d("Network", "Connected");
            return true;
        } else {
            checkNetworkConnection();
            Log.d("Network", "Not Connected");
            return false;
        }
    }

    public void checkNetworkConnection() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("No internet Connection");
        builder.setMessage("Please turn on internet connection to continue");
        builder.setNegativeButton("close", (dialog, which) -> dialog.dismiss());
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }


    @Override
    public void onBackPressed() {

        super.onBackPressed();
        Intent a = new Intent(Intent.ACTION_MAIN);
        a.addCategory(Intent.CATEGORY_HOME);
        a.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(a);
        finishAffinity();
    }
}


