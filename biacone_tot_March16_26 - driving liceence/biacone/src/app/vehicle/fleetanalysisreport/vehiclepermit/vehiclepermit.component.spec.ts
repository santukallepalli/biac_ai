import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclepermitComponent } from './vehiclepermit.component';

describe('VehiclepermitComponent', () => {
  let component: VehiclepermitComponent;
  let fixture: ComponentFixture<VehiclepermitComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclepermitComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclepermitComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
