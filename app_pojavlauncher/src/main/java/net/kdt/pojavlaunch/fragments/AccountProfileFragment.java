package net.kdt.pojavlaunch.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
    private Spinner mSwitch;
    private MinecraftAccount mAccount;
    private boolean mSwitching;

    private final ActivityResultLauncher<String> mPickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                try {
                    byte[] data = readUri(uri);
                    uploadSkin(data, "classic");
                } catch (Throwable t) {
                    mStatus.setText("Failed to read image");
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
        mSwitch = view.findViewById(R.id.account_switch);
        mChangeSkin.setOnClickListener(v -> showSkinOptions());
        mChangeCape.setOnClickListener(v -> changeCape());
        setupAccountSwitcher();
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
        mSwitch.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int position, long id) {
                if (mSwitching) return;
                String selected = names.get(position);
                PojavProfile.setCurrentProfile(requireContext(), selected);
                loadCurrentAccount();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
    }

    private void loadCurrentAccount() {
        mAccount = PojavProfile.getCurrentProfileContent(requireContext(), null);
        if (mAccount == null) {
            mStatus.setText("No account found");
            return;
        }
        mName.setText(mAccount.username);
        mStatus.setText("Loading profile...");
        Tools.runOnUiThread(() -> { });
        PojavApplication.sExecutorService.execute(() -> fetchProfile(false));
    }

    private void fetchProfile(boolean retryAfterRefresh) {
        if (mAccount == null) return;
        try {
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
                    mStatus.setText("Token refresh failed");
                }
                return;
            }
            if (code < 200 || code >= 300) {
                mStatus.setText("Profile load failed (" + code + ")");
                conn.disconnect();
                loadCached();
                return;
            }
            String body = Tools.read(conn.getInputStream());
            conn.disconnect();
            JSONObject json = new JSONObject(body);
            if (json.has("name")) mName.setText(json.optString("name", mAccount.username));

            String skinUrl = null;
            String skinVariant = "classic";
            JSONArray skins = json.optJSONArray("skins");
            if (skins != null) {
                for (int i = 0; i < skins.length(); i++) {
                    JSONObject s = skins.getJSONObject(i);
                    if (s.optString("state").equalsIgnoreCase("ACTIVE") || skinUrl == null) {
                        skinUrl = s.optString("url");
                        skinVariant = s.optString("variant", "classic");
                        if (s.optString("state").equalsIgnoreCase("ACTIVE")) break;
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
                byte[] skinBytes = download(skinUrl);
                cache("skin", skinBytes);
                final boolean slim = "slim".equalsIgnoreCase(skinVariant);
                requireActivity().runOnUiThread(() -> {
                    mViewer.setSlim(slim);
                    mViewer.setSkinBytes(skinBytes);
                    mStatus.setText("Skin loaded");
                });
            } else {
                loadCachedSkin();
            }
            if (capeUrl != null) {
                byte[] capeBytes = download(capeUrl);
                cache("cape", capeBytes);
                requireActivity().runOnUiThread(() -> mViewer.setCapeBytes(capeBytes));
            } else {
                loadCachedCape();
            }
        } catch (Throwable t) {
            mStatus.setText("Failed to load profile");
            loadCached();
        }
    }

    private boolean refreshToken() {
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
            latch.await(30, TimeUnit.SECONDS);
            if (holder[0] != null) {
                mAccount = holder[0];
                return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private byte[] download(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setUseCaches(false);
        c.connect();
        if (c.getResponseCode() < 200 || c.getResponseCode() >= 300) throw new RuntimeException("HTTP " + c.getResponseCode());
        InputStream is = c.getInputStream();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) >= 0) baos.write(buf, 0, n);
        is.close();
        c.disconnect();
        return baos.toByteArray();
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
            requireActivity().runOnUiThread(() -> {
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
            requireActivity().runOnUiThread(() -> mViewer.setCapeBytes(data));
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
                    try {
                        byte[] data = download(et.getText().toString().trim());
                        uploadSkin(data, "classic");
                    } catch (Throwable t) {
                        mStatus.setText("Download failed");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void uploadSkin(byte[] data, String variant) {
        PojavApplication.sExecutorService.execute(() -> {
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
                    requireActivity().runOnUiThread(() -> mStatus.setText("Skin uploaded"));
                    fetchProfile(false);
                } else {
                    requireActivity().runOnUiThread(() -> mStatus.setText("Skin upload failed (" + code + ")"));
                }
            } catch (Throwable t) {
                requireActivity().runOnUiThread(() -> mStatus.setText("Skin upload error"));
            }
        });
    }

    private void changeCape() {
        PojavApplication.sExecutorService.execute(() -> {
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
                requireActivity().runOnUiThread(() -> {
                    new android.app.AlertDialog.Builder(requireContext())
                            .setTitle("Change cape")
                            .setItems(labels.toArray(new String[0]), (d, which) -> {
                                String id = ids.get(which);
                                PojavApplication.sExecutorService.execute(() -> setCape(id));
                            })
                            .show();
                });
            } catch (Throwable t) {
                requireActivity().runOnUiThread(() -> mStatus.setText("Failed to load capes"));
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
            fetchProfile(false);
        } catch (Throwable t) {
            requireActivity().runOnUiThread(() -> mStatus.setText("Cape change failed"));
        }
    }
}
