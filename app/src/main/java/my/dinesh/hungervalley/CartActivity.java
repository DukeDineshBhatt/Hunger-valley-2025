package my.dinesh.hungervalley;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Objects;

import static my.dinesh.hungervalley.MyApplication.getContext;

public class CartActivity extends BaseActivity {

    private LinearLayoutManager linearLayoutManager;
    private DatabaseReference mCartListDatabase;
    private RecyclerView recyclerView;
    ProgressBar progressBar;
    LinearLayout layout_empty;
    RelativeLayout layout;
    String uId, restaurantId;
    int flags, discount_int, intent_total_price, a, f, fValue;
    TextView package_fee, txt_package_fee, empty_text;
    ImageView empty_cart_img;

    DatabaseReference mCartDatabase, mRestaurantDatabase, mUserDatabase, mAdminDatabase;
    String location;
    MyAdapter adapter;
    TextView restaurant, total_price, to_pay, discount;

    ArrayList<CartDataSetGet> list;
    Button place;
    ImageView banner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        recyclerView = findViewById(R.id.upload_list);
        progressBar = findViewById(R.id.progressBar);
        layout_empty =  findViewById(R.id.layout_empty);
        layout = findViewById(R.id.layout);
        restaurant = findViewById(R.id.restaurant);
        total_price = findViewById(R.id.total_price);
        to_pay = findViewById(R.id.to_pay);
        discount =  findViewById(R.id.discount);
        place =  findViewById(R.id.place);
        banner = findViewById(R.id.banner);
        package_fee = findViewById(R.id.package_fee);
        txt_package_fee = findViewById(R.id.txt_package_fees);
        empty_cart_img = findViewById(R.id.cart_image);
        empty_text = findViewById(R.id.empty_text);

        flags = getWindow().getDecorView().getSystemUiVisibility(); // get current flag
        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
        getWindow().getDecorView().setSystemUiVisibility(flags);
        getWindow().setStatusBarColor(Color.WHITE);

        SharedPreferences shared = getSharedPreferences("myAppPrefs", MODE_PRIVATE);
        uId = (shared.getString("user_id", ""));

        intent_total_price = getIntent().getIntExtra("total_price", 0);
        Log.d("TOTAL", "" + intent_total_price);

        //SharedPreferences shared = getSharedPreferences("myAppPrefs", MODE_PRIVATE);
        restaurantId = (shared.getString("restaurant", ""));

        mCartListDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View");
        mCartDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);
        mAdminDatabase = FirebaseDatabase.getInstance().getReference().child("Admin");
        mRestaurantDatabase = FirebaseDatabase.getInstance().getReference().child("Restaurants").child(restaurantId);


        mAdminDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                txt_package_fee.setText(Objects.requireNonNull(dataSnapshot.child("Fee Name").getValue()).toString());

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        mUserDatabase = FirebaseDatabase.getInstance().getReference().child("Users").child(uId);
        mAdminDatabase = FirebaseDatabase.getInstance().getReference().child("Admin").child("Locations");

        mUserDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.child("Address").exists()) {

                    progressBar.setVisibility(View.VISIBLE);

                    location = Objects.requireNonNull(dataSnapshot.child("Address").child("location").getValue()).toString();

                    mAdminDatabase.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                            for (DataSnapshot areaSnapshot : dataSnapshot.getChildren()) {
                                if (Objects.requireNonNull(areaSnapshot.child("areaName").getValue()).toString().equals(location)) {

                                    package_fee.setText(Objects.requireNonNull(areaSnapshot.child("areaPrice").getValue()).toString());
                                    progressBar.setVisibility(View.GONE);
                                }

                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            progressBar.setVisibility(View.GONE);

                        }
                    });


                } else {
                    package_fee.setText("20");
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);

            }
        });

        restaurant.setText(restaurantId);

        mCartDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.hasChildren()) {

                    mRestaurantDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                            if (dataSnapshot.hasChildren()){
                                String banner_url = Objects.requireNonNull(dataSnapshot.child("Banner").getValue()).toString();

                                Picasso
                                        .get()
                                        .load(banner_url)
                                        .into(banner);
                            }

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });

                    progressBar.setVisibility(View.GONE);
                    layout_empty.setVisibility(View.INVISIBLE);
                    layout.setVisibility(View.VISIBLE);

                    if (dataSnapshot.child("Total price").exists()) {

                        intent_total_price = Integer.parseInt(Objects.requireNonNull(dataSnapshot.child("Total price").getValue()).toString());

                    } else {

                        mCartDatabase.child("Total price").setValue(intent_total_price);
                    }


                    mCartListDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);
                    mCartListDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                            total_price.setText(Objects.requireNonNull(dataSnapshot.child("Total price").getValue()).toString());

                            a = Integer.parseInt(total_price.getText().toString());

                            f = a + Integer.parseInt(package_fee.getText().toString());

                            mRestaurantDatabase.addValueEventListener(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                                    if (dataSnapshot.child("Discount").exists()) {

                                        String s = Objects.requireNonNull(dataSnapshot.child("Discount").getValue()).toString();
                                        discount_int = Integer.parseInt(s);

                                        discount.setText(s);

                                        float final_Value = f - discount_int;

                                        to_pay.setText(String.valueOf(final_Value));

                                    } else {

                                        //to_pay.setText(String.valueOf(f));

                                        to_pay.setText(String.valueOf(a));


                                        int a = Integer.parseInt(to_pay.getText().toString());

                                        fValue = a + Integer.parseInt(package_fee.getText().toString());

                                        to_pay.setText(String.valueOf(fValue));

                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError databaseError) {

                                }
                            });

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });


                    linearLayoutManager = new LinearLayoutManager(CartActivity.this);
                    recyclerView.setLayoutManager(linearLayoutManager);
                    //recyclerView.setHasFixedSize(true);
                    recyclerView.setNestedScrollingEnabled(false);
                    progressBar.setVisibility(View.VISIBLE);

                    mCartListDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId).child(restaurantId);

                    mCartListDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                            list = new ArrayList<>();

                            for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {

                                CartDataSetGet p = dataSnapshot1.getValue(CartDataSetGet.class);
                                list.add(p);

                            }

                            adapter = new MyAdapter(CartActivity.this, list);
                            recyclerView.setAdapter(adapter);

                            progressBar.setVisibility(View.GONE);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(CartActivity.this, "Opsss.... Something is wrong", Toast.LENGTH_SHORT).show();
                        }
                    });


                } else {

                    progressBar.setVisibility(View.GONE);
                    layout_empty.setVisibility(View.VISIBLE);
                    layout.setVisibility(View.GONE);

                    FirebaseDatabase.getInstance().getReference().child("Main Images").addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                            Glide.with(getContext()).
                                    load(Objects.requireNonNull(dataSnapshot.child("Empty Cart").child("Image").getValue()).toString())
                                    .placeholder(R.drawable.cart_image)
                                    .fitCenter()
                                    .into(empty_cart_img);

                            empty_text.setText(Objects.requireNonNull(dataSnapshot.child("Empty Cart").child("Text").getValue()).toString());

                            progressBar.setVisibility(View.GONE);

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            progressBar.setVisibility(View.GONE);

                        }
                    });


                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);

            }
        });

        place.setOnClickListener(v -> mUserDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.child("Address").exists()) {

                    Intent intent = new Intent(CartActivity.this, ConfirmOrder.class);

                    intent.putExtra("tax_price", Integer.parseInt(package_fee.getText().toString()));
                    startActivity(intent);

                } else {

                    Intent intent = new Intent(CartActivity.this, SetAddress.class);
                    startActivity(intent);

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        }));


    }


    @Override
    int getContentViewId() {
        return R.layout.activity_cart;

    }

    @Override
    int getNavigationMenuItemId() {
        return R.id.cart;
    }


    @Override
    public void onBackPressed() {

        super.onBackPressed();
        Intent intent = new Intent(CartActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
