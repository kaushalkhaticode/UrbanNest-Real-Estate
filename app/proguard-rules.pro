# UrbanNest is an educational debug prototype. Release shrinking is disabled.
# Keep the database and crypto entry points if shrinking is turned on later.
-keep class com.urbannest.realestate.database.** { *; }
-keep class com.urbannest.realestate.security.** { *; }
