# Part 10 (stage 3): Sending email asynchronously, retry and dead letter queue

A Spring Boot 4.1.2 application receives the orders of the Moc shop and sends the confirmation email in two ways: inside the request (2 seconds slower because the simulated email server is slow),
or by putting the job in a RabbitMQ queue and answering right away. There is a retry inside the consumer and a dead letter queue for the messages that fail for good. The SMTP server is Mailpit (a fake one, only for experiments).

## Run

```
docker compose up -d          # the first run takes a few minutes because Maven downloads the libraries; wait for the line "Started EmailApplication" in `docker compose logs app`
sh scenario.sh                # needs curl; sample result: sample-output.txt, sample log: sample-log.txt
docker compose down -v
```

UIs: RabbitMQ http://localhost:15674 (guest/guest), Mailpit http://localhost:8026.

## Limits

An address containing `fail` always fails, an address containing `retry` fails the first two times: this is simulated in `EmailSender`, it is not a real SMTP error. No real SMTP, no duplicate sending (idempotency), and no moving messages from the dead queue back to the work queue.
