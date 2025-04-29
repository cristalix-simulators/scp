package dev.matswuuu.scp.game.plugin;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.aop.framework.AopInfrastructureBean;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ApplicationContextEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.*;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.scheduling.support.ScheduledMethodRunnable;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.util.StringValueResolver;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArenaScheduledAnnotationBeanPostProcessor extends ScheduledAnnotationBeanPostProcessor {

//    public static final String DEFAULT_TASK_SCHEDULER_BEAN_NAME = TaskSchedulerRouter.DEFAULT_TASK_SCHEDULER_BEAN_NAME;
//
//    final Set<Class<?>> nonAnnotatedClasses = Collections.newSetFromMap(new ConcurrentHashMap<>(64));
//    final Map<Object, Set<ScheduledTask>> scheduledTasks = new IdentityHashMap<>(16);
//    final ScheduledTaskRegistrar registrar;
//
//    Object scheduler;
//    StringValueResolver embeddedValueResolver;
//    String beanName;
//    BeanFactory beanFactory;
//    ApplicationContext applicationContext;
//    TaskSchedulerRouter localScheduler;
//
//    public ArenaScheduledAnnotationBeanPostProcessor() {
//        this(new ScheduledTaskRegistrar());
//    }
//
//    public ArenaScheduledAnnotationBeanPostProcessor(ScheduledTaskRegistrar registrar) {
//        Assert.notNull(registrar, "ScheduledTaskRegistrar must not be null");
//        this.registrar = registrar;
//    }
//
//    @Override
//    public void setApplicationContext(@NotNull ApplicationContext applicationContext) {
//        this.applicationContext = applicationContext;
//        if (beanFactory == null) beanFactory = applicationContext;
//    }
//
//    @Override
//    public void afterSingletonsInstantiated() {
//        nonAnnotatedClasses.clear();
//        if (applicationContext == null) finishRegistration();
//    }
//
//    private void finishRegistration() {
//        if (scheduler != null) {
//            registrar.setScheduler(scheduler);
//        } else {
//            localScheduler = new TaskSchedulerRouter();
//            localScheduler.setBeanName(beanName);
//            localScheduler.setBeanFactory(beanFactory);
//            registrar.setTaskScheduler(localScheduler);
//        }
//
//        if (beanFactory instanceof ListableBeanFactory lbf) {
//            var beans = lbf.getBeansOfType(SchedulingConfigurer.class);
//            var configurers = new ArrayList<>(beans.values());
//            AnnotationAwareOrderComparator.sort(configurers);
//
//            for (var configurer : configurers)
//                configurer.configureTasks(registrar);
//        }
//
//        registrar.afterPropertiesSet();
//    }
//
//    private boolean isAopInfrastructure(Object bean) {
//        return bean instanceof AopInfrastructureBean ||
//                bean instanceof TaskScheduler ||
//                bean instanceof ScheduledExecutorService;
//    }
//
//    private Map<Method, Set<ArenaScheduled>> getAnnotatedMethods(Class<?> targetClass) {
//        return MethodIntrospector.selectMethods(targetClass,
//                (MethodIntrospector.MetadataLookup<Set<ArenaScheduled>>) method -> {
//                    var scheduledAnnotations = AnnotatedElementUtils.getMergedRepeatableAnnotations(
//                            method, ArenaScheduled.class, ArenaScheduled.class);
//                    return (scheduledAnnotations.isEmpty() ? null : scheduledAnnotations);
//                });
//    }
//
//    @NotNull
//    @Override
//    public Object postProcessAfterInitialization(@NotNull Object bean, @NotNull String beanName) {
//        if (isAopInfrastructure(bean)) return bean;
//
//        var targetClass = AopProxyUtils.ultimateTargetClass(bean);
//        if (nonAnnotatedClasses.contains(targetClass) &&
//                AnnotationUtils.isCandidateClass(targetClass, List.of(ArenaScheduled.class, ArenaSchedules.class))) {
//            return bean;
//        }
//
//        var annotatedMethods = getAnnotatedMethods(targetClass);
//        if (annotatedMethods.isEmpty()) {
//            nonAnnotatedClasses.add(targetClass);
//            log.trace("No @ArenaScheduled annotations found on bean class: {}", targetClass);
//        } else {
//            annotatedMethods.forEach((method, scheduledAnnotations) ->
//                    scheduledAnnotations.forEach(scheduled -> processScheduledSync(scheduled, method, bean)));
//
//            log.trace("{} @ArenaScheduled methods processed on bean '{}':{}",
//                    annotatedMethods.size(), beanName, annotatedMethods);
//        }
//        return bean;
//    }
//
//    private void processScheduledSync(ArenaScheduled scheduled, Method method, Object bean) {
//        try {
//            var task = createRunnable(bean, method);
//            processScheduledTask(scheduled, task, method, bean);
//        } catch (IllegalArgumentException ex) {
//            throw new IllegalStateException("Could not create recurring task for @Scheduled method '%s': %s"
//                    .formatted(method.getName(), ex.getMessage()));
//        }
//    }
//
//    private void processScheduledTask(ArenaScheduled scheduled, Runnable runnable,
//                                      Method method, Object bean) {
//        try {
//            var processedSchedule = false;
//            var errorMessage = "Exactly one of the 'cron', 'fixedDelay' or 'fixedRate' attributes is required";
//
//            var tasks = new LinkedHashSet<ScheduledTask>(4);
//
//            var initialDelay = toDuration(scheduled.initialDelay(), scheduled.timeUnit());
//            var initialDelayString = scheduled.initialDelayString();
//            if (StringUtils.hasText(initialDelayString)) {
//                Assert.isTrue(initialDelay.isNegative(), "Specify 'initialDelay' or 'initialDelayString', not both");
//
//                if (embeddedValueResolver != null)
//                    initialDelayString = embeddedValueResolver.resolveStringValue(initialDelayString);
//
//                if (StringUtils.hasLength(initialDelayString)) {
//                    try {
//                        initialDelay = toDuration(initialDelayString, scheduled.timeUnit());
//                    } catch (RuntimeException ex) {
//                        throw new IllegalArgumentException("Invalid initialDelayString value \"%s\";%s".formatted(initialDelayString, ex));
//                    }
//                }
//            }
//
//            var cron = scheduled.cron();
//            if (StringUtils.hasText(cron)) {
//                var zone = scheduled.zone();
//                if (embeddedValueResolver != null) {
//                    cron = embeddedValueResolver.resolveStringValue(cron);
//                    zone = embeddedValueResolver.resolveStringValue(zone);
//                }
//
//                if (StringUtils.hasLength(cron)) {
//                    Assert.isTrue(initialDelay.isNegative(), "'initialDelay' not supported for cron triggers");
//                    processedSchedule = true;
//
//                    if (!Scheduled.CRON_DISABLED.equals(cron)) {
//                        var trigger = StringUtils.hasText(zone) ?
//                                new CronTrigger(cron, StringUtils.parseTimeZoneString(zone)) :
//                                new CronTrigger(cron);
//                        tasks.add(registrar.scheduleCronTask(new CronTask(runnable, trigger)));
//                    }
//                }
//            }
//
//            var delayToUse = (initialDelay.isNegative() ? Duration.ZERO : initialDelay);
//
//            var fixedDelay = toDuration(scheduled.fixedDelay(), scheduled.timeUnit());
//            if (!fixedDelay.isNegative()) {
//                Assert.isTrue(!processedSchedule, errorMessage);
//                processedSchedule = true;
//                tasks.add(registrar.scheduleFixedDelayTask(new FixedDelayTask(runnable, fixedDelay, delayToUse)));
//            }
//
//            var fixedDelayString = scheduled.fixedDelayString();
//            if (StringUtils.hasText(fixedDelayString)) {
//                if (embeddedValueResolver != null)
//                    fixedDelayString = embeddedValueResolver.resolveStringValue(fixedDelayString);
//
//                if (StringUtils.hasLength(fixedDelayString)) {
//                    Assert.isTrue(!processedSchedule, errorMessage);
//                    processedSchedule = true;
//                    try {
//                        fixedDelay = toDuration(fixedDelayString, scheduled.timeUnit());
//                        tasks.add(registrar.scheduleFixedDelayTask(new FixedDelayTask(runnable, fixedDelay, delayToUse)));
//                    } catch (RuntimeException ex) {
//                        throw new IllegalArgumentException(
//                                "Invalid fixedDelayString value \"%s\"; %s".formatted(fixedDelayString, ex));
//                    }
//                }
//            }
//
//            // Check fixed rate
//            var fixedRate = toDuration(scheduled.fixedRate(), scheduled.timeUnit());
//            if (!fixedRate.isNegative()) {
//                Assert.isTrue(!processedSchedule, errorMessage);
//                processedSchedule = true;
//                tasks.add(registrar.scheduleFixedRateTask(new FixedRateTask(runnable, fixedRate, delayToUse)));
//            }
//
//            var fixedRateString = scheduled.fixedRateString();
//            if (StringUtils.hasText(fixedRateString)) {
//                if (embeddedValueResolver != null)
//                    fixedRateString = embeddedValueResolver.resolveStringValue(fixedRateString);
//
//                if (StringUtils.hasLength(fixedRateString)) {
//                    Assert.isTrue(!processedSchedule, errorMessage);
//                    processedSchedule = true;
//                    try {
//                        fixedRate = toDuration(fixedRateString, scheduled.timeUnit());
//                        tasks.add(registrar.scheduleFixedRateTask(new FixedRateTask(runnable, fixedRate, delayToUse)));
//                    } catch (RuntimeException ex) {
//                        throw new IllegalArgumentException(
//                                "Invalid fixedRateString value \"%s\"; %s".formatted(fixedRateString, ex));
//                    }
//                }
//            }
//
//            if (!processedSchedule) {
//                if (initialDelay.isNegative())
//                    throw new IllegalArgumentException("One-time task only supported with specified initial delay");
//                tasks.add(registrar.scheduleOneTimeTask(new OneTimeTask(runnable, delayToUse)));
//            }
//
//            // Finally register the scheduled tasks
//            synchronized (scheduledTasks) {
//                var regTasks = scheduledTasks.computeIfAbsent(bean, v -> new LinkedHashSet<>(4));
//                regTasks.addAll(tasks);
//            }
//        } catch (IllegalArgumentException ex) {
//            throw new IllegalStateException(
//                    "Encountered invalid @ArenaScheduled method '%s': %s".formatted(method.getName(), ex.getMessage()));
//        }
//    }
//
//    protected Runnable createRunnable(Object target, Method method) {
//        Assert.isTrue(method.getParameterCount() == 0,
//                "Only no-arg methods may be annotated with @ArenaScheduled");
//        var invocableMethod = AopUtils.selectInvocableMethod(method, target.getClass());
//        return new ScheduledMethodRunnable(
//                target,
//                invocableMethod,
//                ArenaScheduled.SCHEDULER_NAME,
//                registrar::getObservationRegistry
//        );
//    }
//
//    private static Duration toDuration(long value, TimeUnit timeUnit) {
//        try {
//            return Duration.of(value, timeUnit.toChronoUnit());
//        } catch (Exception ex) {
//            throw new IllegalArgumentException(
//                    "Unsupported unit %s for value \"%s\": %s".formatted(timeUnit, value, ex.getMessage()));
//        }
//    }
//
//    private static Duration toDuration(String value, TimeUnit timeUnit) {
//        if (isDurationString(value)) return Duration.parse(value);
//        return toDuration(Long.parseLong(value), timeUnit);
//    }
//
//    private static boolean isDurationString(String value) {
//        return (value.length() > 1 && (isP(value.charAt(0)) || isP(value.charAt(1))));
//    }
//
//    private static boolean isP(char ch) {
//        return (ch == 'P' || ch == 'p');
//    }
//
//    @Override
//    public Set<ScheduledTask> getScheduledTasks() {
//        var result = new LinkedHashSet<ScheduledTask>();
//        synchronized (scheduledTasks) {
//            var allTasks = scheduledTasks.values();
//            for (var tasks : allTasks)
//                result.addAll(tasks);
//        }
//        result.addAll(registrar.getScheduledTasks());
//        return result;
//    }
//
//    @Override
//    public void postProcessBeforeDestruction(Object bean, String beanName) {
//        Set<ScheduledTask> tasks;
//        synchronized (scheduledTasks) {
//            tasks = scheduledTasks.remove(bean);
//        }
//
//        if (tasks != null) {
//            for (ScheduledTask task : tasks)
//                task.cancel(false);
//        }
//    }
//
//    @Override
//    public boolean requiresDestruction(Object bean) {
//        synchronized (scheduledTasks) {
//            return (scheduledTasks.containsKey(bean));
//        }
//    }
//
//    @Override
//    public void destroy() {
//        synchronized (scheduledTasks) {
//            var allTasks = scheduledTasks.values();
//            for (var tasks : allTasks) {
//                for (var task : tasks)
//                    task.cancel(false);
//            }
//            scheduledTasks.clear();
//        }
//
//        registrar.destroy();
//        if (localScheduler != null) localScheduler.destroy();
//    }
//
//    @Override
//    public void onApplicationEvent(ApplicationContextEvent event) {
//        if (event.getApplicationContext() != applicationContext) return;
//
//        if (event instanceof ContextRefreshedEvent) finishRegistration();
//        else if (event instanceof ContextClosedEvent) {
//            synchronized (scheduledTasks) {
//                var allTasks = scheduledTasks.values();
//                for (Set<ScheduledTask> tasks : allTasks) {
//                    for (ScheduledTask task : tasks) {
//                        task.cancel(false);
//                    }
//                }
//            }
//        }
//    }

}
