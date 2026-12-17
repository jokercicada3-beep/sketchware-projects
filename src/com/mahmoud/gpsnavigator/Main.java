package com.mahmoud.gpsnavigator;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.RelativeLayout;
import android.widget.Toast;

public class Main extends Activity {
    private WebView webView;
    private double currentLat = 0, currentLng = 0;
    private boolean hasLocation = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        RelativeLayout layout = new RelativeLayout(this);
        layout.setLayoutParams(new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT));

        webView = new WebView(this);
        webView.setId(1001);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT);
        layout.addView(webView, params);

        setContentView(layout);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setGeolocationDatabasePath(getFilesDir().getPath() + "/geolocation");

        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new AndroidBridge(this), "AndroidBridge");

        webView.loadDataWithBaseURL(null, MAP_HTML, "text/html", "UTF-8", null);
    }

    private class AndroidBridge {
        private final Activity activity;
        AndroidBridge(Activity activity) { this.activity = activity; }

        @JavascriptInterface
        public void setCurrentLocation(double lat, double lng) {
            currentLat = lat;
            currentLng = lng;
            hasLocation = true;
        }

        @JavascriptInterface
        public void showToast(String msg) {
            activity.runOnUiThread(() -> Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show());
        }

        @JavascriptInterface
        public String getCurrentLocation() {
            return hasLocation ? currentLat + "," + currentLng : "";
        }
    }

    private static final String MAP_HTML =
        "<!DOCTYPE html>" +
        "<html>" +
        "<head>" +
        "<meta charset='utf-8' />" +
        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
        "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css' />" +
        "<style>" +
        "#map { height: 100vh; width: 100vw; }" +
        ".controls { position: absolute; top: 10px; left: 10px; right: 10px; z-index: 1000; background: white; padding: 10px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.2); display: flex; gap: 8px; flex-wrap: wrap; }" +
        "input[type=text] { flex: 1; min-width: 200px; padding: 8px; border: 1px solid #ccc; border-radius: 4px; }" +
        "button { padding: 8px 14px; border: none; border-radius: 4px; background: #007bff; color: white; cursor: pointer; }" +
        "button.secondary { background: #6c757d; }" +
        "button:active { background: #0056b3; }" +
        "#status { margin-top: 8px; font-size: 14px; color: #333; }" +
        "</style>" +
        "</head>" +
        "<body>" +
        "<div class='controls'>" +
        "<input type='text' id='searchInput' placeholder='ابحث عن عنوان...' />" +
        "<button id='btnSearch'>بحث</button>" +
        "<button id='btnLocate' class='secondary'>موقعي</button>" +
        "<button id='btnRoute'>أسرع طريق إلى الوجهة</button>" +
        "<div id='status'>جاهز</div>" +
        "</div>" +
        "<div id='map'></div>" +
        "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>" +
        "<script>" +
        "const map = L.map('map', { zoomControl: false }).setView([30.0444, 31.2357], 6);" +
        "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19, attribution: '© OpenStreetMap' }).addTo(map);" +
        "let currentMarker, destMarker, routeLine;" +
        "let currentLatLng = null;" +
        "let destLatLng = null;" +
        "const status = document.getElementById('status');" +
        "function setStatus(msg) { status.textContent = msg; }" +
        "document.getElementById('btnLocate').onclick = function() {" +
        "  setStatus('جاري تحديد موقعك...');" +
        "  if (!navigator.geolocation) { setStatus('المتصفح لا يدعم تحديد الموقع'); return; }" +
        "  navigator.geolocation.getCurrentPosition(function(pos) {" +
        "    currentLatLng = [pos.coords.latitude, pos.coords.longitude];" +
        "    if (AndroidBridge) AndroidBridge.setCurrentLocation(currentLatLng[0], currentLatLng[1]);" +
        "    map.setView(currentLatLng, 15);" +
        "    if (currentMarker) map.removeLayer(currentMarker);" +
        "    currentMarker = L.marker(currentLatLng).addTo(map).bindPopup('موقعي الحالي').openPopup();" +
        "    setStatus('تم تحديد موقعك الحالي');" +
        "  }, function(err) { setStatus('فشل تحديد الموقع: ' + err.message); });" +
        "};" +
        "document.getElementById('btnSearch').onclick = async function() {" +
        "  const q = document.getElementById('searchInput').value.trim();" +
        "  if (!q) { setStatus('أدخل عنواناً'); return; }" +
        "  setStatus('جاري البحث عن العنوان...');" +
        "  try {" +
        "    const res = await fetch('https://nominatim.openstreetmap.org/search?format=json&limit=1&q=' + encodeURIComponent(q), { headers: { 'Accept-Language': 'ar' } });" +
        "    const data = await res.json();" +
        "    if (!data || data.length === 0) { setStatus('لم يتم العثور على العنوان'); return; }" +
        "    const lat = parseFloat(data[0].lat);" +
        "    const lon = parseFloat(data[0].lon);" +
        "    destLatLng = [lat, lon];" +
        "    map.setView(destLatLng, 15);" +
        "    if (destMarker) map.removeLayer(destMarker);" +
        "    destMarker = L.marker(destLatLng).addTo(map).bindPopup('الوجهة: ' + data[0].display_name).openPopup();" +
        "    setStatus('تم العثور على الوجهة: ' + data[0].display_name);" +
        "  } catch (e) { setStatus('خطأ في البحث: ' + e.message); }" +
        "};" +
        "document.getElementById('btnRoute').onclick = async function() {" +
        "  if (!currentLatLng) { setStatus('الرجاء تحديد موقعك الحالي أولاً'); return; }" +
        "  if (!destLatLng) { setStatus('الرجاء البحث عن وجهة أولاً'); return; }" +
        "  setStatus('جاري حساب أسرع طريق...');" +
        "  try {" +
        "    const url = 'https://router.project-osrm.org/route/v1/driving/' + currentLatLng[1] + ',' + currentLatLng[0] + ';' + destLatLng[1] + ',' + destLatLng[0] + '?overview=full&geometries=polyline';" +
        "    const res = await fetch(url);" +
        "    const data = await res.json();" +
        "    if (!data.routes || data.routes.length === 0) { setStatus('لا يوجد مسار متاح'); return; }" +
        "    const route = data.routes[0];" +
        "    const coords = route.geometry.coordinates.map(function(c) { return [c[1], c[0]]; });" +
        "    const distance = (route.distance / 1000).toFixed(2);" +
        "    const duration = Math.round(route.duration / 60);" +
        "    if (routeLine) map.removeLayer(routeLine);" +
        "    routeLine = L.polyline(coords, { color: '#007bff', weight: 6 }).addTo(map);" +
        "    map.fitBounds(routeLine.getBounds(), { padding: [50, 50] });" +
        "    setStatus('أسرع طريق: ' + distance + ' كم، المدة المتوقعة: ' + duration + ' دقيقة');" +
        "  } catch (e) { setStatus('خطأ في حساب المسار: ' + e.message); }" +
        "};" +
        "</script>" +
        "</body>" +
        "</html>";
}