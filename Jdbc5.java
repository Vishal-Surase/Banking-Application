package com.pro2;

import java.sql.*;
import java.util.Scanner;

public class Jdbc5 {
    String driver = "oracle.jdbc.OracleDriver";
    String Dburl = "jdbc:oracle:thin:@localhost:1521:orcl";
    String DbUname = "system";
    String DbPwd = "vishal";
    Scanner sc = new Scanner(System.in);

    String sqlQuery1 = "update bankaccount set balance=balance-? where account_no=? and balance>=?";
    String sqlQuery2 = "update bankaccount set balance=balance+? where account_no=?";
    String sqlQuery3 = "INSERT INTO transactionhistory (sender_account_no, receiver_account_no, amount) VALUES (?, ?, ?)";
    
    Connection connect() 
    {
        Connection con = null;
        try 
        { 
            Class.forName(driver);
            con = DriverManager.getConnection(Dburl, DbUname, DbPwd);
            System.out.println("Connection Created");
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        return con;
    }

    void transaction()
    {
        System.out.println("Implementing Transaction Management\n");
        Connection con = connect();
        try 
        {
            con.setAutoCommit(false);

            System.out.println("=============== Banking Transaction System =============");
            System.out.print("Enter Sender Account Number: ");
            String send = sc.nextLine();

            System.out.print("Enter Receiver Account Number: ");
            String receive = sc.nextLine();

            System.out.print("Enter Amount To Transfer: ");
            int amt = Integer.parseInt(sc.nextLine());

            PreparedStatement pstmt = con.prepareStatement(sqlQuery1); 
            pstmt.setInt(1, amt);
            pstmt.setString(2, send);
            pstmt.setInt(3, amt);

            int rowCount = pstmt.executeUpdate();
            if (rowCount == 0)
                throw new RuntimeException("Debit failed or Insufficient balance");

            System.out.println("Amount debited from account: " + send);

            Savepoint sp = con.setSavepoint();
            
            PreparedStatement pstmt2 = con.prepareStatement(sqlQuery2);
            pstmt2.setInt(1, amt);
            pstmt2.setString(2, receive);

            int rowCount2 = pstmt2.executeUpdate();
            if (rowCount2 == 0)
                throw new RuntimeException("Credit failed invalid receiver account");

            System.out.println("Amount credited to account: " + receive);
            
            PreparedStatement pstmt3 =con.prepareStatement(sqlQuery3);
            pstmt3.setString(1,send);
            pstmt3.setString(2,receive);
            pstmt3.setInt(3,amt);
            
            pstmt3.executeUpdate();
            
            con.commit();
            System.out.println("Transaction Successful");

        } 
            catch(Exception e1)
            {
            	e1.printStackTrace();
            }
        
    }

    public static void main(String[] args) {
        Jdbc5 obj = new Jdbc5();
        obj.transaction();
    }
}
