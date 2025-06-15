FROM openjdk:21

WORKDIR /app

COPY ./static-content ./static-content

COPY ./build/libs/phase1-all.jar ./phase1.jar

CMD ["java", "-jar", "phase1.jar"]



        