package com.storeflow.dsa;

public class HashTableTest {
    private HashTable<String, Integer> puckets;
    public HashTableTest() {
        puckets = new HashTable<>();
    }
    public static void main(String[] args) {
        HashTableTest test = new HashTableTest();
        test.puckets.put("Aa", 1);
        test.puckets.put("BB", 2);
        System.out.println("Size = " + test.puckets.size());

        System.out.println("==== GET VALUE ====");
        System.out.println(test.puckets.getValue("Aa"));
        System.out.println(test.puckets.getValue("BB"));

        System.out.println("==== REMOVE VALUE 'Aa'====");
        test.puckets.remove("Aa");
        System.out.println(test.puckets.containsKey("Aa"));
        System.out.println("Size = " + test.puckets.size());
        System.out.println(test.puckets.getValue("BB"));

    }
}

