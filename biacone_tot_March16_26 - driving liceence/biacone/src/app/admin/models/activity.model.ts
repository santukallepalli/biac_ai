import { Module } from './module.model';

export class Activity {
    activityId: number;
    module: Module;
    activityName: string;
    status: string;
    parentActivityId: number;
}

