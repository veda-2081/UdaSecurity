module com.udacity.catpoint.security{
    requires java.desktop;
    requires java.prefs;
    requires com.google.gson;
    requires miglayout;
    requires com.google.common;
    requires com.udacity.catpoint.image;
    opens com.udacity.catpoint.data to com.google.gson;
}