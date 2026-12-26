package software.ulpgc.chess.client;

import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.ports.ChessService;
import software.ulpgc.chess.client.infrastructure.adapters.HttpChessService;

import java.util.Scanner;

public class Main {
    static void main() {
        ChessService service = new HttpChessService("http://localhost:8080");
        Session session = service.createRoom("Ana");
        System.out.println("Room " + session.roomCode() + " created, playing " + session.color());
        System.out.println("Waiting rooms: " + service.waitingRooms());
        service.listen(session.roomCode(), (event, details) -> System.out.println("Event: " + event + " " + details));
        System.out.println("Listening. Press Enter to exit.");
        new Scanner(System.in).nextLine();
    }
}
