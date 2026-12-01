package com.taxurfriends;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.taxurfriends.data.local.LocalDB;
import com.taxurfriends.data.local.entity.UserEntity;
import com.taxurfriends.feature.home.HomeFrag;

public class MainActivity extends AppCompatActivity {
    // Temporary value until the local login flow is implemented.
    private static final String TEST_OWNER_ID = "test-owner";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState == null) {
            ensureTestUserAndOpenHome();
        }
    }

    private void ensureTestUserAndOpenHome() {
        LocalDB database = LocalDB.getInstance(getApplicationContext());
        database.getQueryExecutor().execute(() -> {
            if (database.userDao().findById(TEST_OWNER_ID) == null) {
                database.userDao().insert(new UserEntity(
                        TEST_OWNER_ID,
                        "Test User",
                        "test@example.com"
                ));
            }

            runOnUiThread(() -> getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, HomeFrag.newInstance(TEST_OWNER_ID))
                    .commit());
        });
    }
}
