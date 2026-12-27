package net.kdt.pojavlaunch.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.PojavProfile;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.authenticator.listener.DoneListener;
import net.kdt.pojavlaunch.authenticator.listener.ErrorListener;
import net.kdt.pojavlaunch.authenticator.listener.ProgressListener;
import net.kdt.pojavlaunch.authenticator.microsoft.MicrosoftBackgroundLogin;
import net.kdt.pojavlaunch.customcontrols.SkinViewerView;
import net.kdt.pojavlaunch.value.MinecraftAccount;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class AccountProfileFragment extends Fragment {
    public static final String TAG = "AccountProfileFragment";

    private SkinViewerView mViewer;
    private TextView mName;
    private TextView mStatus;
    private Button mChangeSkin;
    private Button mChangeCape;
    private Button mCopyName;
    private Spinner mSwitch;
    private MinecraftAccount mAccount;
    private boolean mSwitching;
    private volatile boolean mDestroyed;

    private final ActivityResultLauncher<String> mPickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null || !isAlive()) return;
                try {
                    byte[] data = readUri(uri);
                    uploadSkin(data, "classic");
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to read image", t);
                    runOnUi(() -> mStatus.setText("Failed to read image"));
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewer = view.findViewById(R.id.account_skin_viewer);
        mName = view.findViewById(R.id.account_name);
        mStatus = view.findViewById(R.id.account_status);
        mChangeSkin = view.findViewById(R.id.account_change_skin);
        mChangeCape = view.findViewById(R.id.account_change_cape);
        mCopyName = view.findViewById(R.id.account_copy_name);
        mSwitch = view.findViewById(R.id.account_switch);
        mChangeSkin.setOnClickListener(v -> showSkinOptions());
        mChangeCape.setOnClickListener(v -> changeCape());
        if (mCopyName != null) mCopyName.setOnClickListener(v -> copyAccountName());
        setupAccountSwitcher();
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Activity activity = getActivity();
                if (activity instanceof androidx.fragment.app.FragmentActivity) {
                    Tools.backToMainMenu((androidx.fragment.app.FragmentActivity) activity);
                }
            }
        });
        loadCurrentAccount();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mViewer != null) mViewer.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mViewer != null) mViewer.onPause();
    }

    @Override
    public void onDestroyView() {
        mDestroyed = true;
        super.onDestroyView();
    }

    private void setupAccountSwitcher() {
        File dir = new File(Tools.DIR_ACCOUNT_NEW);
        List<String> names = new ArrayList<>();
        if (dir.exists() && dir.isDirectory()) {
            for (File f : dir.listFiles()) {
                String n = f.getName();
                if (n.endsWith(".json")) names.add(n.substring(0, n.length() - 5));
            }
        }
        ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, names);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mSwitch.setAdapter(ad);
        if (names.size() <= 1) mSwitch.setVisibility(View.GONE);
        mSwitch.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int position, long id) {
                if (mSwitching || !isAlive()) return;
                String selected = names.get(position);
                try {
                    PojavProfile.setCurrentProfile(requireContext(), selected);
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to switch account", t);
                    return;
                }
                loadCurrentAccount();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
    }

    private void loadCurrentAccount() {
        if (!isAlive()) return;
        try {
            mAccount = PojavProfile.getCurrentProfileContent(requireContext(), null);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to load current account", t);
            mAccount = null;
        }
        if (mAccount == null) {
            runOnUi(() -> mStatus.setText("No account found"));
            return;
        }
        runOnUi(() -> {
            mName.setText(mAccount.username);
            mStatus.setText("Loading profile...");
        });
        if (isOfflineAccount(mAccount)) {
            runOnUi(() -> mStatus.setText("Offline account"));
            loadCached();
            return;
        }
        PojavApplication.sExecutorService.execute(() -> {
            if (!isAlive()) return;
            fetchProfile(false);
        });
    }

    private boolean isOfflineAccount(MinecraftAccount account) {
        if (account == null) return true;
        String token = account.accessToken;
        return token == null || token.trim().isEmpty() || "-".equals(token.trim());
    }

    private boolean isAlive() {
        return !mDestroyed && isAdded() && getView() != null && getActivity() != null;
    }

    private void runOnUi(Runnable r) {
        Activity activity = getActivity();
        if (!isAlive() || activity == null) return;
        activity.runOnUiThread(() -> {
            if (!isAlive()) return;
            try {
                r.run();
            } catch (Throwable t) {
                Log.e(TAG, "UI update failed", t);
            }
        });
    }

    private void fetchProfile(boolean retryAfterRefresh) {
        if (!isAlive() || mAccount == null) return;
        try {
            if (isOfflineAccount(mAccount)) {
                runOnUi(() -> mStatus.setText("Offline account"));
                loadCached();
                return;
            }
            HttpURLConnection conn = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile").openConnection();
            conn.setRequestProperty("Authorization", "Bearer " + mAccount.accessToken);
            conn.setUseCaches(false);
            conn.connect();
            int code = conn.getResponseCode();
            if (code == 401 && !retryAfterRefresh) {
                conn.disconnect();
                if (refreshToken()) {
                    fetchProfile(true);
                } else {
                    runOnUi(() -> mStatus.setText("Token refresh failed"));
                }
                return;
            }
            if (code < 200 || code >= 300) {
                conn.disconnect();
                runOnUi(() -> mStatus.setText("Profile load failed (" + code + ")"));
                loadCached();
                return;
            }
            String body = Tools.read(conn.getInputStream());
            conn.disconnect();
            JSONObject json = new JSONObject(body);
            final String profileName = json.optString("name", mAccount.username);
            runOnUi(() -> mName.setText(profileName));

            String skinUrl = null;
            String skinVariant = "classic";
            JSONArray skins = json.optJSONArray("skins");
            if (skins != null) {
                for (int i = 0; i < skins.length(); i++) {
                    JSONObject sk = skins.getJSONObject(i);
                    if (sk.optString("state").equalsIgnoreCase("ACTIVE") || skinUrl == null) {
                        skinUrl = sk.optString("url");
                        skinVariant = sk.optString("variant", "classic");
                        if (sk.optString("state").equalsIgnoreCase("ACTIVE")) break;
                    }
                }
            }
            String capeUrl = null;
            String capeId = null;
            JSONArray capes = json.optJSONArray("capes");
            if (capes != null) {
                for (int i = 0; i < capes.length(); i++) {
                    JSONObject c = capes.getJSONObject(i);
                    if (c.optString("state").equalsIgnoreCase("ACTIVE")) {
                        capeUrl = c.optString("url");
                        capeId = c.optString("id");
                        break;
                    }
                }
            }

            if (skinUrl != null) {
                if (skinUrl.toLowerCase().startsWith("http://")) skinUrl = "https://" + skinUrl.substring(7);
                try {
                    byte[] skinBytes = download(skinUrl);
                    cache("skin", skinBytes);
                    final boolean slim = "slim".equalsIgnoreCase(skinVariant);
                    runOnUi(() -> {
                        mViewer.setSlim(slim);
                        mViewer.setSkinBytes(skinBytes);
                        mStatus.setText("Skin loaded");
                    });
                } catch (Throwable t) {
                    Log.e(TAG, "Skin download failed", t);
                    runOnUi(() -> mStatus.setText("Skin download failed"));
                    loadCachedSkin();
                    if (mViewer != null) mViewer.setDefaultSkin();
                }
            } else {
                loadCachedSkin();
                if (mViewer != null) mViewer.setDefaultSkin();
            }
            if (capeUrl != null) {
                if (capeUrl.toLowerCase().startsWith("http://")) capeUrl = "https://" + capeUrl.substring(7);
                try {
                    byte[] capeBytes = download(capeUrl);
                    cache("cape", capeBytes);
                    runOnUi(() -> mViewer.setCapeBytes(capeBytes));
                } catch (Throwable t) {
                    Log.e(TAG, "Cape download failed", t);
                    loadCachedCape();
                }
            } else {
                loadCachedCape();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to load profile", t);
            if (!isAlive()) return;
            runOnUi(() -> mStatus.setText("Failed to load profile"));
            loadCached();
        }
    }

    private boolean refreshToken() {
        if (!isAlive() || mAccount == null) return false;
        try {
            final MinecraftAccount[] holder = new MinecraftAccount[1];
            final Throwable[] err = new Throwable[1];
            CountDownLatch latch = new CountDownLatch(1);
            MicrosoftBackgroundLogin login = new MicrosoftBackgroundLogin(true, mAccount.msaRefreshToken);
            login.performLogin(new ProgressListener() {
                @Override public void onLoginProgress(int step) { }
            }, new DoneListener() {
                @Override public void onLoginDone(MinecraftAccount account) {
                    holder[0] = account;
                    latch.countDown();
                }
            }, new ErrorListener() {
                @Override public void onLoginError(Throwable exception) {
                    err[0] = exception;
                    latch.countDown();
                }
            });
            boolean finished = latch.await(30, TimeUnit.SECONDS);
            if (!finished) {
                Log.e(TAG, "Token refresh timed out");
                return false;
            }
            if (!isAlive()) return false;
            if (holder[0] != null) {
                mAccount = holder[0];
                try {
                    PojavProfile.setCurrentProfile(requireContext(), mAccount.username);
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to save refreshed profile", t);
                }
                return true;
            }
            if (err[0] != null) Log.e(TAG, "Token refresh failed", err[0]);
        } catch (Throwable t) {
            Log.e(TAG, "Token refresh error", t);
        }
        return false;
    }

    private byte[] download(String url) throws Exception {
        String fixedUrl = url == null ? "" : url.trim();
        if (fixedUrl.toLowerCase().startsWith("http://")) {
            fixedUrl = "https://" + fixedUrl.substring(7);
        }
        HttpURLConnection c = (HttpURLConnection) new URL(fixedUrl).openConnection();
        c.setRequestProperty("User-Agent", "AmethystLauncher/1.0");
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setInstanceFollowRedirects(true);
        c.setUseCaches(false);
        InputStream is = null;
        try {
            c.connect();
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) {
                Log.e(TAG, "Download failed, HTTP " + code + " for " + fixedUrl);
                throw new RuntimeException("HTTP " + code + " for " + fixedUrl);
            }
            is = c.getInputStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) >= 0) baos.write(buf, 0, n);
            return baos.toByteArray();
        } finally {
            if (is != null) try { is.close(); } catch (Throwable ignored) { }
            c.disconnect();
        }
    }

    private void cache(String kind, byte[] data) throws Exception {
        File dir = new File(Tools.DIR_CACHE, "amethyst_account");
        dir.mkdirs();
        String hash = sha256(data);
        File out = new File(dir, kind + "_" + hash + ".png");
        if (!out.exists()) {
            java.io.FileOutputStream fos = new java.io.FileOutputStream(out);
            fos.write(data);
            fos.close();
        }
        File marker = new File(dir, "current_" + kind + ".txt");
        java.io.FileWriter fw = new java.io.FileWriter(marker);
        fw.write(out.getAbsolutePath());
        fw.close();
    }

    private void loadCached() {
        loadCachedSkin();
        loadCachedCape();
    }

    private void loadCachedSkin() {
        try {
            File marker = new File(Tools.DIR_CACHE, "amethyst_account/current_skin.txt");
            if (!marker.exists()) return;
            String path = new String(java.nio.file.Files.readAllBytes(marker.toPath()), StandardCharsets.UTF_8).trim();
            File f = new File(path);
            if (!f.exists()) return;
            byte[] data = readAllBytes(f);
            runOnUi(() -> {
                mViewer.setSkinBytes(data);
                mStatus.setText("Offline skin");
            });
        } catch (Throwable ignored) { }
    }

    private void loadCachedCape() {
        try {
            File marker = new File(Tools.DIR_CACHE, "amethyst_account/current_cape.txt");
            if (!marker.exists()) return;
            String path = new String(java.nio.file.Files.readAllBytes(marker.toPath()), StandardCharsets.UTF_8).trim();
            File f = new File(path);
            if (!f.exists()) return;
            byte[] data = readAllBytes(f);
            runOnUi(() -> mViewer.setCapeBytes(data));
        } catch (Throwable ignored) { }
    }

    private byte[] readAllBytes(File f) throws Exception {
        InputStream is = new FileInputStream(f);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) >= 0) baos.write(buf, 0, n);
        is.close();
        return baos.toByteArray();
    }

    private byte[] readUri(Uri uri) throws Exception {
        InputStream is = requireContext().getContentResolver().openInputStream(uri);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) >= 0) baos.write(buf, 0, n);
        is.close();
        return baos.toByteArray();
    }

    private String sha256(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] d = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : d) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private void showSkinOptions() {
        String[] opts = new String[]{"From file", "From URL"};
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Change skin")
                .setItems(opts, (d, which) -> {
                    if (which == 0) mPickImage.launch("image/*");
                    else promptSkinUrl();
                })
                .show();
    }

    private void promptSkinUrl() {
        final EditText et = new EditText(requireContext());
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Skin URL")
                .setView(et)
                .setPositiveButton("Upload", (d, w) -> {
                    PojavApplication.sExecutorService.execute(() -> {
                        if (!isAlive() || mAccount == null) return;
                        try {
                            String skinUrlInput = et.getText().toString().trim();
                            if (skinUrlInput.toLowerCase().startsWith("http://")) skinUrlInput = "https://" + skinUrlInput.substring(7);
                            byte[] data = download(skinUrlInput);
                            uploadSkin(data, "classic");
                        } catch (Throwable t) {
                            Log.e(TAG, "Skin URL download failed", t);
                            runOnUi(() -> mStatus.setText("Download failed"));
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void uploadSkin(byte[] data, String variant) {
        PojavApplication.sExecutorService.execute(() -> {
            if (!isAlive() || mAccount == null) return;
            try {
                String boundary = "----AmethystBoundary" + System.currentTimeMillis();
                HttpURLConnection conn = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile/skins").openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + mAccount.accessToken);
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                conn.setDoOutput(true);
                java.io.OutputStream os = conn.getOutputStream();
                String part = "--" + boundary + "\r\n" +
                        "Content-Disposition: form-data; name=\"variant\"\r\n\r\n" +
                        variant + "\r\n";
                os.write(part.getBytes(StandardCharsets.UTF_8));
                String header = "--" + boundary + "\r\n" +
                        "Content-Disposition: form-data; name=\"file\"; filename=\"skin.png\"\r\n" +
                        "Content-Type: image/png\r\n\r\n";
                os.write(header.getBytes(StandardCharsets.UTF_8));
                os.write(data);
                os.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
                os.close();
                int code = conn.getResponseCode();
                if (code == 401) {
                    if (refreshToken()) uploadSkin(data, variant);
                    return;
                }
                if (code >= 200 && code < 300) {
                    runOnUi(() -> mStatus.setText("Skin uploaded"));
                    if (isAlive()) fetchProfile(false);
                } else {
                    runOnUi(() -> mStatus.setText("Skin upload failed (" + code + ")"));
                }
            } catch (Throwable t) {
                Log.e(TAG, "Skin upload error", t);
                runOnUi(() -> mStatus.setText("Skin upload error"));
            }
        });
    }

    private void changeCape() {
        if (!isAlive() || mAccount == null) return;
        PojavApplication.sExecutorService.execute(() -> {
            if (!isAlive() || mAccount == null) return;
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile").openConnection();
                conn.setRequestProperty("Authorization", "Bearer " + mAccount.accessToken);
                conn.setUseCaches(false);
                conn.connect();
                if (conn.getResponseCode() == 401) {
                    conn.disconnect();
                    if (!refreshToken()) return;
                    changeCape();
                    return;
                }
                String body = Tools.read(conn.getInputStream());
                conn.disconnect();
                JSONObject json = new JSONObject(body);
                JSONArray capes = json.optJSONArray("capes");
                List<String> labels = new ArrayList<>();
                List<String> ids = new ArrayList<>();
                labels.add("None");
                ids.add(null);
                if (capes != null) {
                    for (int i = 0; i < capes.length(); i++) {
                        JSONObject c = capes.getJSONObject(i);
                        labels.add(c.optString("alias", c.optString("id")));
                        ids.add(c.optString("id"));
                    }
                }
                runOnUi(() -> {
                    new android.app.AlertDialog.Builder(requireContext())
                            .setTitle("Change cape")
                            .setItems(labels.toArray(new String[0]), (d, which) -> {
                                String id = ids.get(which);
                                PojavApplication.sExecutorService.execute(() -> setCape(id));
                            })
                            .show();
                });
            } catch (Throwable t) {
                Log.e(TAG, "Failed to load capes", t);
                runOnUi(() -> mStatus.setText("Failed to load capes"));
            }
        });
    }

    private void setCape(String capeId) {
        try {
            if (capeId == null) {
                HttpURLConnection conn = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile/capes/active").openConnection();
                conn.setRequestMethod("DELETE");
                conn.setRequestProperty("Authorization", "Bearer " + mAccount.accessToken);
                conn.connect();
                conn.disconnect();
            } else {
                HttpURLConnection conn = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile/capes/active").openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Authorization", "Bearer " + mAccount.accessToken);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.getOutputStream().write(("{\"capeId\":\"" + capeId + "\"}").getBytes(StandardCharsets.UTF_8));
                conn.connect();
                conn.disconnect();
            }
            if (isAlive()) fetchProfile(false);
        } catch (Throwable t) {
            Log.e(TAG, "Cape change failed", t);
            runOnUi(() -> mStatus.setText("Cape change failed"));
        }
    }
    private void copyAccountName() {
        if (!isAlive() || mAccount == null) return;
        try {
            String name = mAccount.username == null ? "" : mAccount.username;
            if (name.trim().isEmpty()) {
                runOnUi(() -> mStatus.setText("No name to copy"));
                return;
            }
            android.content.ClipboardManager cm = (android.content.ClipboardManager) requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(android.content.ClipData.newPlainText("account", name));
                runOnUi(() -> mStatus.setText("Name copied"));
            } else {
                runOnUi(() -> mStatus.setText("Copy failed"));
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to copy account name", t);
            runOnUi(() -> mStatus.setText("Copy failed"));
        }
    }

}
