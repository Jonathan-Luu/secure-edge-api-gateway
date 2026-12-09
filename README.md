# secure-edge-api-gateway
Java API gateway that validates chat requests, identifies users, enforces tier-based Redis rate limits, and forwards approved requests to an AI backend.  
CSC 138 Project 1  
  
I implemented Gateway.java with the following methods: serve(), readRequest(), readLine(), currentWindow(), lookupTier(), and increment().  
The rest of the files were provided by the project scaffolding.  
This project implements a Java-based API gateway that accepts HTTP chat requests, validates and routes them, identifies users through a WHOIS service, tracks usage with Redis, enforces default and registered-user rate limits, and forwards approved queries to an AI backend. It includes supporting time, WHOIS, Redis, and fLLM services, along with clients, test data, startup scripts, and documentation for running the complete networked system.  

__Stage A · Start the provided services__  
**Terminal 1**  
`$ ./start.sh`  
> Starting P1 services:  
>   Time:   127.0.0.1:21037  
>   WHOIS:  127.0.0.1:21043  
>   Redis:  127.0.0.1:21379  
>   fLLM:   http://127.0.0.1:21904/v1/chat/completions  
> Press Ctrl-C to stop all services.  
> ELIZA_PROVIDER_READY http://127.0.0.1:21904/v1/chat/completions  
> TIME_READY tcp=21037 udp=21037  
> WHOIS_READY tcp=21043  
> REDIS_RESP_READY tcp=21379  

__Stage B · Run the gateway__  
**Terminal 2**  
`$ java Gateway.java`  
> GATEWAY_READY http://127.0.0.1:8080/chat model=local-eliza  
  
__Stage C · Test your client__  
**Terminal 3**  
__Basic success__  
  
`curl -i -X POST \`  
`  -H "X-User-ID: alice" \`  
`  -H "Content-Type: text/plain" \`  
`  --data "How are you today?" \`  
`  http://127.0.0.1:8080/chat`  
Expected: 200 OK with an ELIZA-style response. Alice is registered with a limit of 10, so the first request should always succeed.  
  
__Default caller rate limit__  
Use an unknown user ID and send four requests. The first three should return 200, and the fourth should return 429:  
  
`USER="test-$$"`  
`for i in 1 2 3 4; do`  
`  echo "--- Request $i ---"`  
  `curl -s -o /dev/null -w "HTTP %{http_code}\n" -X POST \`  
    `-H "X-User-ID: $USER" \`  
    `-H "Content-Type: text/plain" \`  
    `--data "Hello" \`  
    `http://127.0.0.1:8080/chat`  
`done`  
  
The $$ shell variable expands to the process ID of the current shell. Using it as part of the user ID creates a fresh user each time you run the script, so previous test runs do not affect the count. You should see:  
  
> --- Request 1 ---  
> HTTP 200  
> --- Request 2 ---  
> HTTP 200  
> --- Request 3 ---  
> HTTP 200  
> --- Request 4 ---  
> HTTP 429  

__Concurrency testing__  
This test sends 6 concurrent requests for the same default user and checks that exactly 3 receive 200 and exactly 3 receive 429:  
  
`USER="burst-$$"`  
`for i in $(seq 1 6); do`  
`  curl -s -o /dev/null -w "%{http_code}\n" -X POST \`  
`    -H "X-User-ID: $USER" \`  
`    -H "Content-Type: text/plain" \`  
`    --data "Hello" \`  
`    http://127.0.0.1:8080/chat &`  
`done`  
`wait`  
  
The & runs each curl in the background. wait blocks until all of them finish. You should see three 200 lines and three 429 lines, in some order. The order does not matter — concurrency means you cannot predict which specific requests arrive first. But the count must be exactly right.
