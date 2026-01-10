import java.util.*;
import java.util.concurrent.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

class TrainSchedule {
    private String trainId;
    private String route;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private int platform;
    private String status;

    public TrainSchedule(String trainId, String route, LocalTime arrivalTime, LocalTime departureTime, int platform) {
        this.trainId = trainId;
        this.route = route;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.platform = platform;
        this.status = "Scheduled";
    }

    // Getters and setters
    public String getTrainId() { return trainId; }
    public String getRoute() { return route; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public LocalTime getDepartureTime() { return departureTime; }
    public int getPlatform() { return platform; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("Train %-6s %-15s Arr: %-5s Dep: %-5s Platform: %-2d Status: %s",
                trainId, route, arrivalTime.format(formatter), 
                departureTime.format(formatter), platform, status);
    }
}

class Station {
    private String name;
    private List<TrainSchedule> schedules;
    private Map<Integer, Boolean> platformAvailability;
    private final int totalPlatforms;

    public Station(String name, int totalPlatforms) {
        this.name = name;
        this.totalPlatforms = totalPlatforms;
        this.schedules = new ArrayList<>();
        this.platformAvailability = new HashMap<>();
        
        for (int i = 1; i <= totalPlatforms; i++) {
            platformAvailability.put(i, true);
        }
    }

    public synchronized boolean addTrainSchedule(TrainSchedule schedule) {
        int platform = schedule.getPlatform();
        
        // Check if platform is valid
        if (platform < 1 || platform > totalPlatforms) {
            return false;
        }
        
        // Check platform availability for the time slot
        for (TrainSchedule existing : schedules) {
            if (existing.getPlatform() == platform) {
                if ((schedule.getArrivalTime().isBefore(existing.getDepartureTime()) && 
                     schedule.getDepartureTime().isAfter(existing.getArrivalTime()))) {
                    return false;
                }
            }
        }
        
        schedules.add(schedule);
        platformAvailability.put(platform, false);
        return true;
    }

    public synchronized boolean cancelTrainSchedule(String trainId) {
        Iterator<TrainSchedule> iterator = schedules.iterator();
        while (iterator.hasNext()) {
            TrainSchedule schedule = iterator.next();
            if (schedule.getTrainId().equals(trainId)) {
                platformAvailability.put(schedule.getPlatform(), true);
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public List<TrainSchedule> getSchedules() {
        return new ArrayList<>(schedules);
    }

    public synchronized int findAvailablePlatform(LocalTime arrivalTime, LocalTime departureTime) {
        for (int platform = 1; platform <= totalPlatforms; platform++) {
            if (platformAvailability.get(platform)) {
                return platform;
            }
            
            boolean platformAvailable = true;
            for (TrainSchedule schedule : schedules) {
                if (schedule.getPlatform() == platform) {
                    if ((arrivalTime.isBefore(schedule.getDepartureTime()) && 
                         departureTime.isAfter(schedule.getArrivalTime()))) {
                        platformAvailable = false;
                        break;
                    }
                }
            }
            
            if (platformAvailable) {
                return platform;
            }
        }
        return -1; // No available platform
    }

    public String getName() {
        return name;
    }
}

class TrainSimulator implements Runnable {
    private TrainSchedule schedule;
    private Station station;

    public TrainSimulator(TrainSchedule schedule, Station station) {
        this.schedule = schedule;
        this.station = station;
    }

    @Override
    public void run() {
        try {
            // Simulate train arrival
            schedule.setStatus("En Route");
            System.out.printf("%s - %s is en route to %s%n", 
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 
                schedule.getTrainId(), station.getName());

            // Calculate time until arrival
            long delay = LocalTime.now().until(schedule.getArrivalTime(), java.time.temporal.ChronoUnit.MILLIS);
            if (delay > 0) {
                Thread.sleep(delay);
            }

            // Train arrives
            schedule.setStatus("Arrived");
            System.out.printf("%s - %s has arrived at %s, Platform %d%n", 
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 
                schedule.getTrainId(), station.getName(), schedule.getPlatform());

            // Calculate time until departure
            delay = LocalTime.now().until(schedule.getDepartureTime(), java.time.temporal.ChronoUnit.MILLIS);
            if (delay > 0) {
                Thread.sleep(delay);
            }

            // Train departs
            schedule.setStatus("Departed");
            System.out.printf("%s - %s has departed from %s%n", 
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 
                schedule.getTrainId(), station.getName());

        } catch (InterruptedException e) {
            System.out.printf("%s - %s was cancelled%n", 
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 
                schedule.getTrainId());
        }
    }
}

class PRASASchedulingSystem {
    private Map<String, Station> stations;
    private ExecutorService executorService;
    private Map<String, Future<?>> runningTrains;

    public PRASASchedulingSystem() {
        this.stations = new HashMap<>();
        this.executorService = Executors.newCachedThreadPool();
        this.runningTrains = new HashMap<>();
    }

    public void addStation(String name, int totalPlatforms) {
        stations.put(name, new Station(name, totalPlatforms));
    }

    public boolean scheduleTrain(String stationName, String trainId, String route, 
                               LocalTime arrivalTime, LocalTime departureTime) {
        Station station = stations.get(stationName);
        if (station == null) return false;

        int platform = station.findAvailablePlatform(arrivalTime, departureTime);
        if (platform == -1) return false;

        TrainSchedule schedule = new TrainSchedule(trainId, route, arrivalTime, departureTime, platform);
        if (station.addTrainSchedule(schedule)) {
            TrainSimulator simulator = new TrainSimulator(schedule, station);
            Future<?> future = executorService.submit(simulator);
            runningTrains.put(trainId, future);
            return true;
        }
        return false;
    }

    public boolean cancelTrain(String stationName, String trainId) {
        Station station = stations.get(stationName);
        if (station == null) return false;

        Future<?> future = runningTrains.get(trainId);
        if (future != null) {
            future.cancel(true);
            runningTrains.remove(trainId);
        }

        return station.cancelTrainSchedule(trainId);
    }

    public void viewSchedules(String stationName) {
        Station station = stations.get(stationName);
        if (station == null) {
            System.out.println("Station not found");
            return;
        }

        System.out.println("\nSchedules for " + stationName + ":");
        List<TrainSchedule> schedules = station.getSchedules();
        if (schedules.isEmpty()) {
            System.out.println("No scheduled trains");
        } else {
            schedules.forEach(System.out::println);
        }
    }

    public void shutdown() {
        executorService.shutdownNow();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }

    public static void main(String[] args) {
        PRASASchedulingSystem system = new PRASASchedulingSystem();
        Scanner scanner = new Scanner(System.in);

        // Initialize some stations
        system.addStation("Cape Town", 5);
        system.addStation("Johannesburg", 8);
        system.addStation("Durban", 6);

        while (true) {
            System.out.println("\nPRASA Railway Network Management System");
            System.out.println("1. Add Train Schedule");
            System.out.println("2. Cancel Scheduled Train");
            System.out.println("3. View Train Schedules");
            System.out.println("4. Exit");
            System.out.print("Select option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter station name: ");
                    String station = scanner.nextLine();
                    System.out.print("Enter train ID: ");
                    String trainId = scanner.nextLine();
                    System.out.print("Enter route: ");
                    String route = scanner.nextLine();
                    System.out.print("Enter arrival time (HH:mm): ");
                    LocalTime arrival = LocalTime.parse(scanner.nextLine());
                    System.out.print("Enter departure time (HH:mm): ");
                    LocalTime departure = LocalTime.parse(scanner.nextLine());

                    if (system.scheduleTrain(station, trainId, route, arrival, departure)) {
                        System.out.println("Train scheduled successfully");
                    } else {
                        System.out.println("Failed to schedule train. No available platform or invalid times.");
                    }
                    break;

                case 2:
                    System.out.print("Enter station name: ");
                    station = scanner.nextLine();
                    System.out.print("Enter train ID to cancel: ");
                    trainId = scanner.nextLine();

                    if (system.cancelTrain(station, trainId)) {
                        System.out.println("Train cancelled successfully");
                    } else {
                        System.out.println("Train not found or could not be cancelled");
                    }
                    break;

                case 3:
                    System.out.print("Enter station name: ");
                    station = scanner.nextLine();
                    system.viewSchedules(station);
                    break;

                case 4:
                    system.shutdown();
                    scanner.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option");
            }
        }
    }
}