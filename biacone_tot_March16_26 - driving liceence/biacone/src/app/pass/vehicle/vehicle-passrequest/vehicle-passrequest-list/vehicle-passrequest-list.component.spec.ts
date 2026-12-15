import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclePassrequestListComponent } from './vehicle-passrequest-list.component';

describe('VehiclePassrequestListComponent', () => {
  let component: VehiclePassrequestListComponent;
  let fixture: ComponentFixture<VehiclePassrequestListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclePassrequestListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclePassrequestListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
