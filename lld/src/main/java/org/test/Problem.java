//package org.test;
//
///**
// *
// * Challan
// * - enter total amount
// * - Twelve thousand
// *
// *
// * 1 <= 99Cr
// *
// * singleDigit = ['zero', 'one', 'two', ..., 'nine', .... , 'nine-teen']
// * tensArray = ['', '', 'twenty', 'thirty', ..., 'ninety']
// *
// *
// * 81,181
// *
// * XY --> x == 0 --> Y    *****
// *        x == 1 -->
// *        x >= 2 && < 9
// *
// * (99,76,18,187 / 1,00,00,000) --> 65
// *
// *
// * algo fun(num, suffix) {
// *    if (num <= 19) {
// *      singleDigit[num]
// *    } else {
// *      tensArray[num / 10] +  ' ' + singleDigit[num % 10]
// *    }
// *    print suffix
// * }
// *
// *
// * main() {
// *   N
// *   Strin str;
// *   str += fun(N / 10000000, 'crore')
// *   N %= 1000000
// *
// *   str += fun(N / 100000, 'lakh')
// *   N %= 100000
// * }
// *
// * Seventy Six Lakh Eith....
// * Yxx ===> Y hundred (XX)
// *  X % 10
// *
// * X
// * XX
// * XXX
// * XX,XXX
// * XX,XX,XXX
// * (XX,XX,XX,XXX / 100,00,000) * 100,00,000 = XX,00,00,000
// * XX,00,00,000
// * 761891
// */
//public class Problem {
//  private final String[] singles = {
//    "zero",
//    "one",
//    "two",
//    "three",
//    "four",
//    "five",
//    "six",
//    "seven",
//    "eight",
//    "nine"
//  };
//
//  private final String[]
//}
