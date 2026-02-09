FROM openjdk:21

WORKDIR /usr/app

COPY ./static-content ./static-content

COPY ./build/libs/phase1.jar ./phase1.jar

CMD ["java", "-jar", "phase1.jar"]

