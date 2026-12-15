import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclestatusManualComponent } from './vehiclestatus-manual.component';

describe('VehiclestatusManualComponent', () => {
  let component: VehiclestatusManualComponent;
  let fixture: ComponentFixture<VehiclestatusManualComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclestatusManualComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclestatusManualComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
