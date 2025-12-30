package my.dinesh.hungervalley;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.firebase.ui.database.FirebaseRecyclerOptions;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Objects;

public class SingleRestaurant extends AppCompatActivity {

    String restaurantId;
    ImageView header_image;
    DatabaseReference mRestaurantDatabase;
    DatabaseReference mMenuDatabase;
    DatabaseReference mCartDatabase, mAdminDatabase;
    TextView txt_title, txt_type, txt_res_add;
    private RecyclerView recyclerView;
    ProgressBar progressBar;
    LinearLayout cartLayout, layout_rating, rating_layout;
    TextView price, rating, status;

    boolean isRestaurantOff = false;
    String uId;
    int count;
    EditText searchView;
    int totalPrice = 0;
    String booksKey, reasonString;
    boolean isOn;
    boolean isFoodAvailable = true;
    String pricee;
    mainAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_restaurant);

        Toolbar toolbar = findViewById(R.id.toolbar);
        header_image = findViewById(R.id.headerimage);
        txt_title = findViewById(R.id.txt_title);
        txt_type = findViewById(R.id.txt_type);
        txt_res_add =  findViewById(R.id.restaurant_add);
        recyclerView =  findViewById(R.id.my_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        cartLayout =  findViewById(R.id.cart_layout);
        layout_rating =  findViewById(R.id.layout_rating);
        price =  findViewById(R.id.price);
        rating = findViewById(R.id.rating);
        status =  findViewById(R.id.status);
        searchView = findViewById(R.id.searchView);
        rating_layout = findViewById(R.id.rating_layout);

        setSupportActionBar(toolbar);

        Intent intent = getIntent();
        restaurantId = intent.getStringExtra("restauranr_id");
        Objects.requireNonNull(getSupportActionBar()).setTitle(restaurantId);


        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);

        Window w = getWindow();
        w.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        SharedPreferences shared = getSharedPreferences("myAppPrefs", MODE_PRIVATE);
        uId = (shared.getString("user_id", ""));

        mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

        mAdminDatabase = FirebaseDatabase.getInstance().getReference().child("Admin").child("Logout");



        mAdminDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (Objects.requireNonNull(dataSnapshot.child("status").getValue()).toString().equals("on")) {

                    isOn = true;
                } else {

                    isOn = false;

                    if (dataSnapshot.child("Reason").exists()) {

                        reasonString = Objects.requireNonNull(dataSnapshot.child("Reason").getValue()).toString();

                    } else {
                        reasonString = " ";

                    }


                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        mRestaurantDatabase = FirebaseDatabase.getInstance().getReference().child("Restaurants").child(restaurantId);
        mRestaurantDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                String banner_url = Objects.requireNonNull(dataSnapshot.child("Banner").getValue()).toString();
                String type = Objects.requireNonNull(dataSnapshot.child("Restaurant_type").getValue()).toString();
                String res_address = Objects.requireNonNull(dataSnapshot.child("Address").getValue()).toString();

                DecimalFormat df = new DecimalFormat("0.0");

                String Srating = Objects.requireNonNull(dataSnapshot.child("Rating").getValue()).toString();

                if (dataSnapshot.child("Status").exists()) {

                    isRestaurantOff = true;
                    status.setVisibility(View.VISIBLE);

                }

                if (dataSnapshot.child("Reason").exists()) {

                    final String reason = Objects.requireNonNull(dataSnapshot.child("Reason").getValue()).toString();
                    status.setText(reason);


                }

                txt_title.setText(restaurantId);
                txt_type.setText(type);
                txt_res_add.setText(res_address);
                rating.setText(df.format(dataSnapshot.child("Rating").getValue()));

                float a = Float.parseFloat(Srating);

                if (a > 4.0) {

                    layout_rating.setBackgroundResource(R.drawable.star_bg);
                } else if (a > 3.0) {

                    layout_rating.setBackgroundResource(R.drawable.star_bg_two);
                } else {

                    layout_rating.setBackgroundResource(R.drawable.star_bg_three);
                }

                Glide.with(getApplicationContext()).
                        load(banner_url)
                        .into(header_image);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        rating_layout.setOnClickListener(view -> {

            Intent intent1 = new Intent(SingleRestaurant.this, ReviewActivity.class);
            intent1.putExtra("res_id", restaurantId);
            startActivity(intent1);

        });

        mMenuDatabase = FirebaseDatabase.getInstance().getReference().child("Restaurants").child(restaurantId).child("Menu");

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(false);


        FirebaseRecyclerOptions<MenuModel> options =
                new FirebaseRecyclerOptions.Builder<MenuModel>()
                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Restaurants").child(restaurantId).child("Menu"), MenuModel.class)
                        .build();

        adapter = new mainAdapter(options);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(adapter);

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

    private void processSearch(String s) {
        FirebaseRecyclerOptions<MenuModel> options1 =
                new FirebaseRecyclerOptions.Builder<MenuModel>()
                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Restaurants").child(restaurantId).child("Menu").orderByChild("LowerCase_FoodName").startAt(s.toLowerCase()).endAt(s.toLowerCase() + "\uf8ff"), MenuModel.class)
                        .build();

        adapter = new mainAdapter(options1);
        recyclerView.setNestedScrollingEnabled(false);
        adapter.startListening();
        recyclerView.setAdapter(adapter);


    }

    @Override
    protected void onStart() {
        super.onStart();
        if (adapter != null) {
            adapter.startListening();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (adapter != null) {
            adapter.stopListening();
        }
    }


    @Override
    protected void onRestart() {

        super.onRestart();
        adapter.startListening();

    }



    public class mainAdapter extends FirebaseRecyclerAdapter<MenuModel, mainAdapter.myviewholder> {

        public mainAdapter(@NonNull FirebaseRecyclerOptions<MenuModel> options) {
            super(options);
        }

        @Override
        protected void onBindViewHolder(@NonNull myviewholder holder, int position, @NonNull MenuModel model) {
            progressBar.setVisibility(View.GONE);

            holder.setIsRecyclable(false);
            holder.name.setText(model.getFoodName());

            pricee = Integer.toString(model.getPrice());
            String type = model.getType();

            holder.price.setText(pricee);

            if (isRestaurantOff) {

                holder.main_view.setAlpha(0.6f);
            } else {

                holder.main_view.setBackgroundColor(Color.TRANSPARENT);
            }

            if (model.getStatus() != null) {
                isFoodAvailable = false;
                holder.add.setText(model.getStatus());
                holder.add.setEnabled(false);
                holder.main_view.setAlpha(0.6f);

            }

            mCartDatabase.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                    if (dataSnapshot.child(restaurantId).child(model.getFoodName()).exists()) {

                        holder.layout_button.setVisibility(View.VISIBLE);
                        holder.add.setVisibility(View.GONE);

                        holder.textCount.setText(Objects.requireNonNull(dataSnapshot.child(restaurantId).child(model.getFoodName()).child("quantity").getValue()).toString());
                        //int count = Integer.parseInt(String.valueOf(viewHolder.textCount.getText()));

                    }

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });

            if (!type.equals("Non-Veg")) {

                Glide.with(holder.type_image.getContext()).load(R.drawable.veg).into(holder.type_image);


            } else {

                Glide.with(holder.type_image.getContext()).load(R.drawable.non_veg).into(holder.type_image);

            }

            holder.mView.setOnClickListener(v -> {


            });

            mCartDatabase.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                    if (dataSnapshot.hasChildren()) {

                        cartLayout.setVisibility(View.VISIBLE);

                        for (DataSnapshot uniqueKeySnapshot : dataSnapshot.getChildren()) {

                            if (!Objects.equals(uniqueKeySnapshot.getKey(), "Total price")) {

                                booksKey = uniqueKeySnapshot.getKey();

                            }

                        }
                        pricee = Integer.toString(model.getPrice());

                        holder.add.setOnClickListener(view -> {

                            if (isOn) {


                                if (!isRestaurantOff) {


                                    if (restaurantId.equals(booksKey)) {

                                        cartLayout.setClickable(false);

                                        holder.layout_button.setVisibility(View.VISIBLE);
                                        holder.add.setVisibility(View.GONE);

                                        int count = Integer.parseInt(String.valueOf(holder.textCount.getText()));

                                        mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List");

                                        HashMap<String, Object> cartMap = new HashMap<>();
                                        cartMap.put("pName", model.getFoodName());
                                        cartMap.put("price", model.getPrice());
                                        cartMap.put("quantity", count);
                                        cartMap.put("Type", model.getType());

                                        progressBar.setVisibility(View.GONE);

                                        mCartDatabase.child("User View").child(uId).child(restaurantId).child(model.getFoodName())
                                                .updateChildren(cartMap)
                                                .addOnCompleteListener(task -> {

                                                    if (task.isSuccessful()) {

                                                        progressBar.setVisibility(View.GONE);

                                                        mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                                        mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                            @Override
                                                            public void onDataChange(@NonNull DataSnapshot dataSnapshot1) {

                                                                totalPrice = model.getPrice() + Integer.parseInt(Objects.requireNonNull(dataSnapshot1.child("Total price").getValue()).toString());

                                                                mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));

                                                                cartLayout.setOnClickListener(v -> {

                                                                    Intent intent = new Intent(SingleRestaurant.this, CartActivity.class);
                                                                    startActivity(intent);

                                                                });

                                                            }

                                                            @Override
                                                            public void onCancelled(@NonNull DatabaseError databaseError) {

                                                                progressBar.setVisibility(View.GONE);
                                                            }
                                                        });


                                                    }

                                                });


                                    }


                                } else {

                                    AlertDialog.Builder builder1 = new AlertDialog.Builder(SingleRestaurant.this);
                                    builder1.setTitle("This Restaurant is Currently not accepting orders.");
                                    builder1.setCancelable(true);

                                    builder1.setPositiveButton(
                                            "Ok",
                                            (dialog, id) -> dialog.cancel());


                                    AlertDialog alert11 = builder1.create();
                                    alert11.show();
                                }


                            } else {

                                AlertDialog.Builder builder1 = new AlertDialog.Builder(SingleRestaurant.this);
                                builder1.setTitle("Currently not accepting orders");
                                builder1.setMessage(reasonString);
                                builder1.setCancelable(true);

                                builder1.setPositiveButton(
                                        "Ok",
                                        (dialog, id) -> dialog.cancel());


                                AlertDialog alert11 = builder1.create();
                                alert11.show();

                            }

                        });


                        holder.buttonInc.setOnClickListener(view -> {

                            holder.buttonInc.setEnabled(false);

                            progressBar.setVisibility(View.VISIBLE);
                            cartLayout.setClickable(false);

                            count = Integer.parseInt(String.valueOf(holder.textCount.getText()));
                            count++;


                            mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List");

                            HashMap<String, Object> cartMap = new HashMap<>();
                            cartMap.put("pName", model.getFoodName());
                            cartMap.put("price", model.getPrice() * count);
                            cartMap.put("quantity", count);
                            cartMap.put("Type", model.getType());

                            mCartDatabase.child("User View").child(uId).child(restaurantId).child(model.getFoodName())
                                    .updateChildren(cartMap)
                                    .addOnCompleteListener(task -> {

                                        if (task.isSuccessful()) {
                                            pricee = Integer.toString(model.getPrice());

                                            mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                            mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot dataSnapshot2) {

                                                    totalPrice = model.getPrice() + Integer.parseInt(Objects.requireNonNull(dataSnapshot2.child("Total price").getValue()).toString());

                                                    mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));
                                                    holder.textCount.setText(String.valueOf(count));
                                                    cartLayout.setClickable(true);

                                                    progressBar.setVisibility(View.GONE);
                                                    holder.buttonInc.setEnabled(true);

                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError databaseError) {
                                                    progressBar.setVisibility(View.GONE);
                                                }
                                            });

                                        }

                                    });

                        });

                        holder.buttonDec.setOnClickListener(view -> {

                            holder.buttonDec.setEnabled(false);

                            progressBar.setVisibility(View.VISIBLE);
                            cartLayout.setClickable(false);

                            count = Integer.parseInt(String.valueOf(holder.textCount.getText()));

                            if (count == 1) {

                                holder.layout_button.setVisibility(View.GONE);
                                holder.add.setVisibility(View.VISIBLE);

                                mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                mCartDatabase.child(restaurantId).child(model.getFoodName()).removeValue();

                                mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot3) {

                                        totalPrice = -(model.getPrice() - Integer.parseInt(Objects.requireNonNull(dataSnapshot3.child("Total price").getValue()).toString()));

                                        mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));
                                        cartLayout.setClickable(true);

                                        progressBar.setVisibility(View.GONE);

                                        holder.buttonDec.setEnabled(true);

                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {

                                        progressBar.setVisibility(View.GONE);
                                    }
                                });

                            } else if (count > 0) {

                                count--;


                                mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List");


                                HashMap<String, Object> cartMap = new HashMap<>();
                                cartMap.put("pName", model.getFoodName());
                                cartMap.put("price", model.getPrice() * count);
                                cartMap.put("quantity", count);
                                cartMap.put("Type", model.getType());

                                mCartDatabase.child("User View").child(uId).child(restaurantId).child(model.getFoodName())
                                        .updateChildren(cartMap)
                                        .addOnCompleteListener(task -> {

                                            if (task.isSuccessful()) {


                                                mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                                mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot3) {

                                                        totalPrice = -(model.getPrice() - Integer.parseInt(Objects.requireNonNull(dataSnapshot3.child("Total price").getValue()).toString()));

                                                        mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));
                                                        holder.textCount.setText(String.valueOf(count));

                                                        progressBar.setVisibility(View.GONE);

                                                        cartLayout.setClickable(true);

                                                    }

                                                    @Override
                                                    public void onCancelled(@NonNull DatabaseError databaseError) {

                                                    }
                                                });
                                            }

                                        });

                            }

                        });


                    } else {

                        SharedPreferences mPrefs = getSharedPreferences("myAppPrefs", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = mPrefs.edit();
                        editor.putString("restaurant", restaurantId);
                        editor.apply();

                        cartLayout.setVisibility(View.GONE);

                        holder.add.setOnClickListener(view -> {

                            if (!isRestaurantOff) {

                                if (isOn) {

                                    progressBar.setVisibility(View.VISIBLE);
                                    cartLayout.setClickable(false);

                                    holder.layout_button.setVisibility(View.VISIBLE);
                                    holder.add.setVisibility(View.GONE);

                                    int count = Integer.parseInt(String.valueOf(holder.textCount.getText()));

                                    mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List");

                                    pricee = Integer.toString(model.getPrice());
                                    HashMap<String, Object> cartMap = new HashMap<>();
                                    cartMap.put("pName", model.getFoodName());
                                    cartMap.put("price", model.getPrice());
                                    cartMap.put("quantity", count);
                                    cartMap.put("Type", model.getType());

                                    mCartDatabase.child("User View").child(uId).child(restaurantId).child(model.getFoodName())
                                            .updateChildren(cartMap)
                                            .addOnCompleteListener(task -> {

                                                if (task.isSuccessful()) {

                                                    progressBar.setVisibility(View.GONE);

                                                    mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                                    mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                        @Override
                                                        public void onDataChange(@NonNull DataSnapshot dataSnapshot4) {


                                                            mCartDatabase.child("Total price").setValue(model.getPrice());

                                                            cartLayout.setVisibility(View.VISIBLE);
                                                            cartLayout.setClickable(true);

                                                            cartLayout.setOnClickListener(v -> {

                                                                Intent intent = new Intent(SingleRestaurant.this, CartActivity.class);
                                                                startActivity(intent);

                                                            });


                                                        }

                                                        @Override
                                                        public void onCancelled(@NonNull DatabaseError databaseError) {
                                                            progressBar.setVisibility(View.GONE);
                                                        }
                                                    });


                                                }

                                            });


                                } else {

                                    AlertDialog.Builder builder1 = new AlertDialog.Builder(SingleRestaurant.this);
                                    builder1.setTitle("Currently not accepting orders");
                                    builder1.setMessage(reasonString);
                                    builder1.setCancelable(true);

                                    builder1.setPositiveButton(
                                            "Ok",
                                            (dialog, id) -> dialog.cancel());


                                    AlertDialog alert11 = builder1.create();
                                    alert11.show();

                                }

                            } else {

                                AlertDialog.Builder builder1 = new AlertDialog.Builder(SingleRestaurant.this);
                                builder1.setTitle("This Restaurant is Currently not accepting orders");
                                builder1.setCancelable(true);

                                builder1.setPositiveButton(
                                        "Ok",
                                        (dialog, id) -> dialog.cancel());


                                AlertDialog alert11 = builder1.create();
                                alert11.show();

                            }


                        });

                        holder.buttonInc.setOnClickListener(view -> {

                            progressBar.setVisibility(View.VISIBLE);

                            count = Integer.parseInt(String.valueOf(holder.textCount.getText()));
                            count++;


                            mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List");

                            HashMap<String, Object> cartMap = new HashMap<>();
                            cartMap.put("pName", model.getFoodName());
                            cartMap.put("price", Integer.parseInt(pricee) * count);
                            cartMap.put("quantity", count);
                            cartMap.put("Type", model.getType());

                            mCartDatabase.child("User View").child(uId).child(restaurantId).child(model.getFoodName())
                                    .updateChildren(cartMap)
                                    .addOnCompleteListener(task -> {

                                        if (task.isSuccessful()) {

                                            mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                            mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot dataSnapshot5) {

                                                    totalPrice = Integer.parseInt(pricee) + Integer.parseInt(Objects.requireNonNull(dataSnapshot5.child("Total price").getValue()).toString());

                                                    mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));
                                                    holder.textCount.setText(String.valueOf(count));

                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError databaseError) {
                                                    progressBar.setVisibility(View.GONE);
                                                }
                                            });

                                        }

                                    });

                        });

                        holder.buttonDec.setOnClickListener(view -> {

                            progressBar.setVisibility(View.VISIBLE);

                            count = Integer.parseInt(String.valueOf(holder.textCount.getText()));

                            if (count == 1) {

                                holder.layout_button.setVisibility(View.GONE);
                                holder.add.setVisibility(View.VISIBLE);

                                mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                mCartDatabase.child(restaurantId).child(model.getFoodName()).removeValue();

                                mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot6) {

                                        totalPrice = -(Integer.parseInt(pricee) - Integer.parseInt(Objects.requireNonNull(dataSnapshot6.child("Total price").getValue()).toString()));

                                        mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));


                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {

                                        progressBar.setVisibility(View.GONE);
                                    }
                                });

                            } else if (count > 0) {

                                count--;

                                mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List");


                                HashMap<String, Object> cartMap = new HashMap<>();
                                cartMap.put("pName", model.getFoodName());
                                cartMap.put("price", Integer.parseInt(pricee) * count);
                                cartMap.put("quantity", count);
                                cartMap.put("Type", model.getType());

                                mCartDatabase.child("User View").child(uId).child(restaurantId).child(model.getFoodName())
                                        .updateChildren(cartMap)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {

                                                if (task.isSuccessful()) {


                                                    mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

                                                    mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                        @Override
                                                        public void onDataChange(@NonNull DataSnapshot dataSnapshot6) {

                                                            totalPrice = -(Integer.parseInt(pricee) - Integer.parseInt(Objects.requireNonNull(dataSnapshot6.child("Total price").getValue()).toString()));

                                                            mCartDatabase.child("Total price").setValue(String.valueOf(totalPrice));
                                                            holder.textCount.setText(String.valueOf(count));

                                                        }

                                                        @Override
                                                        public void onCancelled(@NonNull DatabaseError databaseError) {

                                                        }
                                                    });
                                                }

                                            }
                                        });

                            }

                        });


                    }

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });


        }


        @NonNull
        @Override
        public myviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_menu_item, parent, false);
            return new myviewholder(view);
        }

        class myviewholder extends RecyclerView.ViewHolder {
            View mView;

            Button buttonInc, buttonDec, add;
            TextView textCount, price, name;
            ImageView type_image;
            LinearLayout layout_button;
            LinearLayout main_view;

            public myviewholder(@NonNull View itemView) {
                super(itemView);

                buttonInc =  itemView.findViewById(R.id.btn_add);
                buttonDec = itemView.findViewById(R.id.btn_minus);
                add = itemView.findViewById(R.id.add);
                textCount =  itemView.findViewById(R.id.text);
                price =  itemView.findViewById(R.id.price);
                type_image = itemView.findViewById(R.id.type_image);
                layout_button = itemView.findViewById(R.id.layout_button);
                main_view = itemView.findViewById(R.id.main_view);
                name = itemView.findViewById(R.id.name);


                mView = itemView;

            }


        }
    }


    @Override
    public void onBackPressed() {

        super.onBackPressed();
        Intent intent = new Intent(SingleRestaurant.this, MainActivity.class);
        startActivity(intent);
        finish();


    }
}
