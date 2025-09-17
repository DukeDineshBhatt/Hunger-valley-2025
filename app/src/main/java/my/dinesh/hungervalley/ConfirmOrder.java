package my.dinesh.hungervalley;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;

import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Objects;

public class ConfirmOrder extends AppCompatActivity {

    int flags, fValue;
    private DatabaseReference mCartListDatabase;
    String uId, restaurantId;
    TextView to_pay, name, mobile, txt_location, txt_locality, txt_landmark, edit_address, mobile2;
    ProgressBar progressbar;
    Button place;
    DatabaseReference mOrderDatabase, mAdminOrderDatabase, mAdminDatabase, mRestaurantDatabase;
    int tax_price;

    String tempPrice;
    boolean isDiscount = false;
    int discountPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_order2);

        flags = getWindow().getDecorView().getSystemUiVisibility(); // get current flag
        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
        getWindow().getDecorView().setSystemUiVisibility(flags);
        getWindow().setStatusBarColor(Color.WHITE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle(" ");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);

        HashMap<String, Object> map = new HashMap<>();
        HashMap<String, Object> map1 = new HashMap<>();

        to_pay = findViewById(R.id.to_pay);
        name = findViewById(R.id.name);
        mobile = findViewById(R.id.mobile);
        txt_location = findViewById(R.id.location);
        txt_locality =  findViewById(R.id.locality);
        txt_landmark =  findViewById(R.id.landmark);
        edit_address = findViewById(R.id.edit_address);
        mobile2 = findViewById(R.id.mobile2);
        place = findViewById(R.id.place);
        progressbar = findViewById(R.id.progressbar);

        SharedPreferences shared = getSharedPreferences("myAppPrefs", MODE_PRIVATE);
        uId = (shared.getString("user_id", ""));
        restaurantId = (shared.getString("restaurant", ""));

        Intent mIntent = getIntent();
        tax_price = mIntent.getIntExtra("tax_price", 0);

        mRestaurantDatabase = FirebaseDatabase.getInstance().getReference().child("Restaurants").child(restaurantId);

        mCartListDatabase = FirebaseDatabase.getInstance().getReference().child("Cart List").child("User View").child(uId);

        mOrderDatabase = FirebaseDatabase.getInstance().getReference().child("Orders List").child("User View").child(uId);
        mAdminOrderDatabase = FirebaseDatabase.getInstance().getReference().child("Orders List").child("Admin View").child(uId);

        DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference().child("Orders List").child("User View").child(uId);

        mAdminDatabase = FirebaseDatabase.getInstance().getReference().child("Admin").child("Logout");


        FirebaseDatabase database = FirebaseDatabase.getInstance();

        DatabaseReference usersRef = database.getReference("Users").child(uId);

        mRestaurantDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.child("Discount").exists()) {

                    isDiscount = true;

                    discountPrice = Integer.parseInt(Objects.requireNonNull(dataSnapshot.child("Discount").getValue()).toString());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


        mCartListDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                progressbar.setVisibility(View.VISIBLE);

                if (isDiscount) {

                    to_pay.setText(Objects.requireNonNull(dataSnapshot.child("Total price").getValue()).toString());

                    int a = Integer.parseInt(to_pay.getText().toString());

                    fValue = a + tax_price;
                    fValue = fValue - discountPrice;
                    to_pay.setText(String.valueOf(fValue));

                    progressbar.setVisibility(View.GONE);


                } else {

                    to_pay.setText(Objects.requireNonNull(dataSnapshot.child("Total price").getValue()).toString());


                    int a = Integer.parseInt(to_pay.getText().toString());

                    fValue = a + tax_price;

                    to_pay.setText(String.valueOf(fValue));

                    progressbar.setVisibility(View.GONE);

                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        mDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.hasChildren()) {

                    tempPrice = Objects.requireNonNull(dataSnapshot.child("Total Price").getValue()).toString();

                    fValue = Integer.parseInt(tempPrice) + fValue;


                } else {

                    fValue = fValue;
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                progressbar.setVisibility(View.VISIBLE);

                String txt_username = Objects.requireNonNull(dataSnapshot.child("username").getValue()).toString();
                String txt_mobile = Objects.requireNonNull(dataSnapshot.child("mobile_number").getValue()).toString();
                name.setText(txt_username);
                mobile.setText(txt_mobile);

                txt_location.setText(Objects.requireNonNull(dataSnapshot.child("Address").child("location").getValue()).toString());
                txt_locality.setText(Objects.requireNonNull(dataSnapshot.child("Address").child("locality").getValue()).toString());
                txt_landmark.setText(Objects.requireNonNull(dataSnapshot.child("Address").child("landmark").getValue()).toString());
                mobile2.setText(Objects.requireNonNull(dataSnapshot.child("Address").child("Mobile").getValue()).toString());

                progressbar.setVisibility(View.GONE);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        edit_address.setOnClickListener(v -> {

            Intent intent = new Intent(ConfirmOrder.this, EditAddress.class);
            startActivity(intent);

        });

        place.setOnClickListener(v -> mAdminDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (Objects.requireNonNull(dataSnapshot.child("status").getValue()).toString().equals("on")) {

                    new AlertDialog.Builder(ConfirmOrder.this)
                            .setMessage("are you sure want to place this Order?")
                            .setNegativeButton(android.R.string.no, null)
                            .setPositiveButton(android.R.string.yes, (arg0, arg1) -> {

                                ProgressDialog dialog = ProgressDialog.show(ConfirmOrder.this, "",
                                        "Please wait...", true);

                                progressbar.setVisibility(View.VISIBLE);

                                mCartListDatabase.child(restaurantId).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot1) {

                                        for (DataSnapshot uniqueKeySnapshot : dataSnapshot1.getChildren()) {

                                            map.put("pName", Objects.requireNonNull(uniqueKeySnapshot.child("pName").getValue()).toString());
                                            map.put("price", Objects.requireNonNull(uniqueKeySnapshot.child("price").getValue()).toString());
                                            map.put("quantity", Objects.requireNonNull(uniqueKeySnapshot.child("quantity").getValue()).toString());
                                            map.put("type", Objects.requireNonNull(uniqueKeySnapshot.child("Type").getValue()).toString());
                                            map.put("res", restaurantId);


                                            mOrderDatabase.child("Orders").child(Objects.requireNonNull(uniqueKeySnapshot.getKey())).updateChildren(map).addOnCompleteListener(task -> {

                                                map1.put("Total Price", fValue);
                                                map1.put("Status", "Pending");

                                                mOrderDatabase.updateChildren(map1).addOnCompleteListener(task2 -> mAdminOrderDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot2) {

                                                        if (dataSnapshot2.hasChildren()) {

                                                            mAdminOrderDatabase.removeValue().addOnCompleteListener(task1 -> mAdminOrderDatabase.child("Orders").child(uniqueKeySnapshot.getKey()).updateChildren(map).addOnCompleteListener(task3 -> {
                                                                mAdminOrderDatabase = FirebaseDatabase.getInstance().getReference().child("Orders List").child("Admin View").child(uId);

                                                                mAdminOrderDatabase.updateChildren(map1).addOnCompleteListener(task4 -> mCartListDatabase.removeValue().addOnCompleteListener(task5 -> {

                                                                    SharedPreferences mPrefs = getSharedPreferences("myAppPrefs", Context.MODE_PRIVATE);
                                                                    SharedPreferences.Editor editor1 = mPrefs.edit();
                                                                    editor1.remove("restaurant");
                                                                    dialog.dismiss();
                                                                    progressbar.setVisibility(View.GONE);

                                                                    Toast.makeText(ConfirmOrder.this, "Order has been placed successfully", Toast.LENGTH_SHORT).show();

                                                                    Intent intent = new Intent(ConfirmOrder.this, OrderActivity.class);
                                                                    startActivity(intent);
                                                                    finish();
                                                                }));

                                                            }));

                                                        } else {
                                                            mAdminOrderDatabase.child("Orders").child(Objects.requireNonNull(uniqueKeySnapshot.getKey())).updateChildren(map).addOnCompleteListener(task6 -> {
                                                                mAdminOrderDatabase = FirebaseDatabase.getInstance().getReference().child("Orders List").child("Admin View").child(uId);

                                                                mAdminOrderDatabase.updateChildren(map1).addOnCompleteListener(task7 -> mCartListDatabase.removeValue().addOnCompleteListener(task8 -> {

                                                                    SharedPreferences mPrefs = getSharedPreferences("myAppPrefs", Context.MODE_PRIVATE);
                                                                    SharedPreferences.Editor editor1 = mPrefs.edit();
                                                                    editor1.remove("restaurant");
                                                                    dialog.dismiss();
                                                                    progressbar.setVisibility(View.GONE);

                                                                    Toast.makeText(ConfirmOrder.this, "Order has been placed successfully", Toast.LENGTH_SHORT).show();

                                                                    Intent intent = new Intent(ConfirmOrder.this, OrderActivity.class);
                                                                    startActivity(intent);
                                                                    finish();
                                                                }));

                                                            });
                                                        }
                                                    }

                                                    @Override
                                                    public void onCancelled(@NonNull DatabaseError databaseError) {

                                                    }
                                                }));

                                            });

                                        }

                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {

                                        progressbar.setVisibility(View.GONE);
                                    }
                                });


                            }).create().show();


                } else {


                    AlertDialog.Builder builder1 = new AlertDialog.Builder(ConfirmOrder.this);
                    builder1.setMessage("Currently not accepting orders!");
                    builder1.setCancelable(false);

                    builder1.setPositiveButton(
                            "Ok",
                            (dialog, id) -> dialog.cancel());


                    AlertDialog alert11 = builder1.create();
                    alert11.show();


                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        }));
    }


}
