# project26

## Team Members:

Anna Zhang
Imaan Ali
Micaiah Finerson

## User stories

1. A bank customer should be able to deposit into an existing account. (Shook)
2. A bank customer should be able to withdraw from an account (Imaan)
3. A bank customer should be able to check their account balance for any account that they currently have (Imaan)
4. A bank customer should be able to view their transaction history for an account. (Anna)
5. A bank customer should be able to create an additional account with the bank. (Anna)
6. A bank customer should be able to close an existing account. (Micaiah)
7. A bank customer should be able to transfer money from one account to another. (Micaiah) 
8. A bank adminstrator should be able to collect fees from existing accounts when necessary. (Micaiah) 
9. A bank adminstrator should be able to add an interest payment to an existing account when necessary. (Micaiah) 
10. A user should be able to create a password and log into their account (Imaan)
11. A bank customer should be able to view their entire bank history and information (Anna)
12. A bank customer should be able to search their transaction history by transaction type. (Anna)
13. Bank administrator should be able to log into their account. User: admin1. Password: admin123. (Micaiah)
14. Bank customer should be able to log out of account (Anna)
15. A bank should be able to make multiple customers accounts (Anna)
16. A bank customer should be able to set a low-balance warning, so they are warned before a withdrawal or transfer leaves less than that amount. (Imaan)
17. A bank customer should be able to change their password. (Imaan)
18. A bank customer should be able to change their username. (Imaan)
19. A bank administrator should be able to freeze and unfreeze an account. A frozen account cannot be withdrawn from, transferred out of, or closed. (Micaiah)

## How to use the app

- **Customer:** choose `1. Customer Login` (built-in login: `customer1` / `password123`) or `3. Create a new customer account`. After 3 wrong passwords you are returned to the start menu.
- **Administrator:** choose `2. Administrator Login` and log in as `admin1` / `admin123`. The administrator menu has `1. Add interest payment`, `3. Collect account fee`, `4. Freeze bank account` and `5. Unfreeze bank account`; each asks for the customer's username and one of their open account IDs.
- New customers and password/username changes are saved in `passwords.txt`.

## What user stories were completed this iteration 

#What user stories do you intend to complete next iteration?  
Imaan- User should be able to make a low-balance warning system if a withdrawal or transfer leaves less than X amount in their bank  
Imaan - User should be able to change their password    
Imaan - User should be able to change their username   
Anna - Bank customer should be able to log out of account  
Anna - A bank should be able to handle multiple customers   
Micaiah - 8    
Micaiah - 10    

## Is there anything that you implemented but doesn't currently work?

Imaan is currently working on the framework for how to incorporate the password protection for account access, so the second user story for her might need to wait until next iteration

## What commands are needed to compile and run your code from the command line?
From cse2307-project-group-9>   
\> bash runApp.sh

or, step by step:  
\> javac -d bin src/main/*.java  
\> java -cp bin main.MainMenu  

