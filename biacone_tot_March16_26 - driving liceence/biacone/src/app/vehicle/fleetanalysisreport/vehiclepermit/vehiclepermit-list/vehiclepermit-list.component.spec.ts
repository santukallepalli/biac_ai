import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclepermitListComponent } from './vehiclepermit-list.component';

describe('VehiclepermitListComponent', () => {
  let component: VehiclepermitListComponent;
  let fixture: ComponentFixture<VehiclepermitListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclepermitListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclepermitListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
