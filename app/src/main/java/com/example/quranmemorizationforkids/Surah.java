package com.example.quranmemorizationforkids;
public class Surah {
    private int number;
    private String name;
    private int ayahsCount;
    private int progressAyah; // آخر آية تم حفظها
    public Surah(int number, String name, int ayahsCount) {
        this.number = number;
        this.name = name;
        this.ayahsCount = ayahsCount;
        this.progressAyah = 0; // القيمة الافتراضية
    }
    public int getNumber() { return number; }
    public String getName() { return name; }
    public int getAyahsCount() { return ayahsCount; }
    public int getProgressAyah() { return progressAyah; }
    public void setProgressAyah(int progressAyah) { this.progressAyah = progressAyah; }
}
