//import java.util.Arrays;

//Abdelrahman
/* 
public class ProjectDS {
    public static void main(String[] args) {
        int[] numbers = {5, 1, 9, 3};

        Arrays.sort(numbers);                       // [1, 3, 5, 9]
        System.out.println(Arrays.toString(numbers));

        int index = Arrays.binarySearch(numbers, 5); // requires sorted array
        System.out.println(index);                   // 2

        int[] copy = Arrays.copyOf(numbers, 6);      // [1, 3, 5, 9, 0, 0]
        Arrays.fill(copy, 4, 6, 99);                 // fills indexes 4 and 5

        System.out.println(Arrays.equals(numbers, copy)); // false
        System.out.println(Arrays.toString(copy));
    }
}
    */

//Malak
//malooka

//Hanan
public class ProjectDS {
 
  
  public static void main(String[]args){
    int []numbers = new int[10];
      numbers[0]=10;
      numbers[1]=20;
      numbers[2]=30;
      numbers[3]=40;
      numbers[4]=50;
      int target=30;
    
      for(int i=0;i<numbers.length;i++){
        if (numbers[i]==target){
          System.out.println("Target value found at index: " + i);
          break;
        }
      }

    }
}
