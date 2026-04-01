# Team Project

- ## How to run:
    1) Clone the repository
            `git clone https://gitlab.cim.rhul.ac.uk/TeamProject08/TeamProject08.git`.
    2) Install and open [Docker Desktop](https://www.docker.com/products/docker-desktop/).
    3) Open a terminal and cd into `/Product/docker`.
    4) Run `docker-compose build --no-cache`.
    5) Run `docker-compose up`. Wait for the app to start up.

- ## After running
    - ## URLs
    - http://localhost:8080/customer to see the customer view
    - http://localhost:8080/waiter to see the waiter view
    - http://localhost:8080/kitchen to see the kitchen view
    - http://localhost:8080/manager to see the manager view
    - ## Logins
        Below are some initialised logins. You can also register your own.
        
    - Email: customer@example.com
    <br>Password: <b>Password123</b>
    <br>Has access to Customer view
    - Email: waiter@example.com
    <br>Password: <b>Password123</b>
    <br>Has access to Waiter view
    - Email: kitchen@example.com
    <br>Password: <b>Password123</b>
    <br>Has access to Kitchen view
    - Email: admin@example.com
    <br>Password: <b>Password123</b>
    <br>Has access to Admin, Kitchen, Waiter views