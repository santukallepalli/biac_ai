import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclePassrequestFormComponent } from './vehicle-passrequest-form.component';

describe('VehiclePassrequestFormComponent', () => {
  let component: VehiclePassrequestFormComponent;
  let fixture: ComponentFixture<VehiclePassrequestFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclePassrequestFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclePassrequestFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
